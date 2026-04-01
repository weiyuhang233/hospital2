package cn.js.ccit.hospital.service.impl;

import cn.js.ccit.hospital.common.exception.BusinessException;
import cn.js.ccit.hospital.domain.entity.Appointment;
import cn.js.ccit.hospital.domain.entity.Schedule;
import cn.js.ccit.hospital.domain.entity.User;
import cn.js.ccit.hospital.domain.enums.AppointmentStatus;
import cn.js.ccit.hospital.domain.enums.ScheduleStatus;
import cn.js.ccit.hospital.mapper.AppointmentMapper;
import cn.js.ccit.hospital.mapper.DoctorMapper;
import cn.js.ccit.hospital.mapper.ScheduleMapper;
import cn.js.ccit.hospital.mapper.UserMapper;
import cn.js.ccit.hospital.service.AppointmentService;
import cn.js.ccit.hospital.service.dto.AppointmentCreateRequest;
import cn.js.ccit.hospital.service.dto.DoctorStatisticsDTO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentMapper appointmentMapper;
    private final ScheduleMapper scheduleMapper;
    private final UserMapper userMapper;
    private final DoctorMapper doctorMapper;
    private final cn.js.ccit.hospital.mapper.MedicalRecordMapper medicalRecordMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(AppointmentCreateRequest request, String username) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        Schedule schedule = scheduleMapper.selectById(request.getScheduleId());
        if (schedule == null) {
            throw new BusinessException("排班不存在");
        }
        if (schedule.getStatus() != ScheduleStatus.OPEN) {
            throw new BusinessException("排班未开放");
        }
        if (schedule.getRemainingSlots() == null || schedule.getRemainingSlots() <= 0) {
            throw new BusinessException("号源不足");
        }
        var doctor = doctorMapper.selectById(schedule.getDoctorId());
        if (doctor == null || Boolean.FALSE.equals(doctor.getEnabled())) {
            throw new BusinessException("医生不可用");
        }
        if (schedule.getScheduleDate() != null && schedule.getScheduleDate().isBefore(LocalDateTime.now().toLocalDate())) {
            throw new BusinessException("排班日期已过，无法预约");
        }
        if (schedule.getSignDeadline() != null && LocalDateTime.now().isAfter(schedule.getSignDeadline())) {
            throw new BusinessException("已过该排班的预约/签到截止时间");
        }

        // 禁止重复预约同一排班（有效状态）
        Long count = appointmentMapper.selectCount(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getUserId, user.getId())
                .eq(Appointment::getScheduleId, schedule.getId())
                .in(Appointment::getStatus, AppointmentStatus.PENDING, AppointmentStatus.SIGNED_IN, AppointmentStatus.COMPLETED));
        if (count != null && count > 0) {
            throw new BusinessException("已预约该排班");
        }

        // 若存在已取消/已过期的同排班预约记录，则复用该记录（避免 uq_appointment_user_schedule 冲突）
        Appointment reusable = appointmentMapper.selectOne(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getUserId, user.getId())
                .eq(Appointment::getScheduleId, schedule.getId())
                .in(Appointment::getStatus, AppointmentStatus.CANCELLED, AppointmentStatus.EXPIRED)
                .last("LIMIT 1"));

        // 乐观锁扣减（无论是复用还是新建，都需要先占用一个号源）
        int affected = scheduleMapper.tryDeductSlot(schedule.getId(), schedule.getVersion());
        if (affected == 0) {
            throw new BusinessException("号源不足或已被占用");
        }

        if (reusable != null) {
            reusable.setDoctorId(schedule.getDoctorId());
            reusable.setDeptId(schedule.getDeptId());
            reusable.setStatus(AppointmentStatus.PENDING);
            reusable.setRemark(request.getRemark());
            reusable.setExpireTime(schedule.getSignDeadline());
            reusable.setSignTime(null);
            reusable.setFinishTime(null);
            reusable.setCancelTime(null);
            appointmentMapper.updateById(reusable);
            return reusable.getId();
        }

        Appointment appointment = new Appointment();
        appointment.setUserId(user.getId());
        appointment.setDoctorId(schedule.getDoctorId());
        appointment.setDeptId(schedule.getDeptId());
        appointment.setScheduleId(schedule.getId());
        appointment.setStatus(AppointmentStatus.PENDING);
        appointment.setRemark(request.getRemark());
        appointment.setExpireTime(schedule.getSignDeadline());
        try {
            appointmentMapper.insert(appointment);
        } catch (org.springframework.dao.DuplicateKeyException ex) {
            throw new BusinessException("操作过快或已预约该排班，请刷新后重试");
        }
        return appointment.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id, String username) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        Appointment appointment = appointmentMapper.selectById(id);
        if (appointment == null || !appointment.getUserId().equals(user.getId())) {
            throw new BusinessException("预约不存在或无权限取消");
        }
        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new BusinessException("当前状态不可取消");
        }
        Schedule schedule = scheduleMapper.selectById(appointment.getScheduleId());
        if (schedule != null && schedule.getScheduleDate() != null) {
            LocalDateTime apptStart = LocalDateTime.of(
                    schedule.getScheduleDate(),
                    schedule.getStartTime() != null ? schedule.getStartTime() : LocalTime.MIDNIGHT);
            if (LocalDateTime.now().isAfter(apptStart.minusDays(1))) {
                throw new BusinessException("已过可取消时间（就诊前1天可取消）");
            }
        }
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancelTime(LocalDateTime.now());
        appointmentMapper.updateById(appointment);
        scheduleMapper.returnSlot(appointment.getScheduleId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void signIn(Long id, String username) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        Appointment appointment = appointmentMapper.selectById(id);
        if (appointment == null || !appointment.getUserId().equals(user.getId())) {
            throw new BusinessException("预约不存在或无权限签到");
        }
        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new BusinessException("当前状态不可签到");
        }

        Schedule schedule = scheduleMapper.selectById(appointment.getScheduleId());
        if (schedule == null) {
            throw new BusinessException("排班不存在");
        }
        if (schedule.getStatus() != ScheduleStatus.OPEN) {
            throw new BusinessException("排班未开放，无法签到");
        }

        // 严格签到窗口：必须到就诊时间（排班开始时间）之后才能签到
        if (schedule.getScheduleDate() == null) {
            throw new BusinessException("排班日期为空，无法签到");
        }
        LocalTime startTime = schedule.getStartTime() != null ? schedule.getStartTime() : LocalTime.MIDNIGHT;
        LocalDateTime apptStart = LocalDateTime.of(schedule.getScheduleDate(), startTime);
        if (LocalDateTime.now().isBefore(apptStart.minusMinutes(15))) {
            throw new BusinessException("未到就诊时间，请在就诊前 15 分钟内签到");
        }

        // 截止时间：优先使用排班 signDeadline，其次使用预约 expireTime（兼容旧数据）
        LocalDateTime deadline = schedule.getSignDeadline() != null ? schedule.getSignDeadline() : appointment.getExpireTime();
        if (deadline != null && !LocalDateTime.now().isBefore(deadline)) {
            throw new BusinessException("已过签到截止时间");
        }

        // 生成排队号：该排班已签到人数 + 1
        Long signedInCount = appointmentMapper.selectCount(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getScheduleId, schedule.getId())
                .eq(Appointment::getStatus, AppointmentStatus.SIGNED_IN));
        appointment.setQueueNum(signedInCount.intValue() + 1);
        
        appointment.setStatus(AppointmentStatus.SIGNED_IN);
        appointment.setSignTime(LocalDateTime.now());
        appointmentMapper.updateById(appointment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void complete(Long id, String username) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        Appointment appointment = appointmentMapper.selectById(id);
        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }
        if (!isAdmin(user.getId()) && !appointment.getDoctorId().equals(findDoctorIdByUserId(user.getId()))) {
            throw new BusinessException("无权完成该预约");
        }
        if (appointment.getStatus() != AppointmentStatus.SIGNED_IN) {
            throw new BusinessException("未签到不可完成");
        }
        Schedule schedule = scheduleMapper.selectById(appointment.getScheduleId());
        if (schedule != null && schedule.getStatus() != ScheduleStatus.OPEN) {
            throw new BusinessException("排班未开放，无法完成");
        }
        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointment.setFinishTime(LocalDateTime.now());
        appointmentMapper.updateById(appointment);
    }

    @Override
    public Page<Appointment> pageMy(long pageNo, long pageSize, String username) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Appointment::getUserId, user.getId()).orderByDesc(Appointment::getId);
        return appointmentMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
    }

    @Override
    public Page<Appointment> pageForDoctor(long pageNo, long pageSize, String doctorUsername, Long scheduleId, AppointmentStatus status) {
        User user = userMapper.findByUsername(doctorUsername);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        Long doctorId = findDoctorIdByUserId(user.getId());
        if (doctorId == null) {
            throw new BusinessException("医生信息不存在");
        }
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Appointment::getDoctorId, doctorId);
        if (scheduleId != null) {
            wrapper.eq(Appointment::getScheduleId, scheduleId);
        }
        if (status != null) {
            wrapper.eq(Appointment::getStatus, status);
        }
        wrapper.orderByDesc(Appointment::getId);
        return appointmentMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
    }

    @Override
    public Page<Appointment> pageForAdmin(long pageNo, long pageSize, Long doctorId, Long userId, AppointmentStatus status) {
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        if (doctorId != null) {
            wrapper.eq(Appointment::getDoctorId, doctorId);
        }
        if (userId != null) {
            wrapper.eq(Appointment::getUserId, userId);
        }
        if (status != null) {
            wrapper.eq(Appointment::getStatus, status);
        }
        wrapper.orderByDesc(Appointment::getId);
        return appointmentMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void expireOverdue() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime oneHourAgo = now.minusHours(1);

        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Appointment::getStatus, AppointmentStatus.PENDING)
                .and(w -> w.lt(Appointment::getExpireTime, now)
                        .or()
                        .lt(Appointment::getCreatedAt, oneHourAgo));

        for (Appointment appointment : appointmentMapper.selectList(wrapper)) {
            Appointment toUpdate = new Appointment();
            toUpdate.setStatus(AppointmentStatus.EXPIRED);
            toUpdate.setCancelTime(now);
            int updated = appointmentMapper.update(toUpdate, new LambdaQueryWrapper<Appointment>()
                    .eq(Appointment::getId, appointment.getId())
                    .eq(Appointment::getStatus, AppointmentStatus.PENDING));
            if (updated > 0) {
                scheduleMapper.returnSlot(appointment.getScheduleId());
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByAdmin(Long id, String adminUsername) {
        User admin = userMapper.findByUsername(adminUsername);
        if (admin == null) {
            throw new BusinessException("用户不存在");
        }
        boolean isAdmin = userMapper.findRolesByUserId(admin.getId()).stream().anyMatch(r -> "ADMIN".equals(r.getCode()));
        if (!isAdmin) {
            throw new BusinessException("无权限");
        }

        Appointment appointment = appointmentMapper.selectById(id);
        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }

        Long recordCnt = medicalRecordMapper.selectCount(new LambdaQueryWrapper<cn.js.ccit.hospital.domain.entity.MedicalRecord>()
                .eq(cn.js.ccit.hospital.domain.entity.MedicalRecord::getAppointmentId, id));
        if (recordCnt != null && recordCnt > 0) {
            throw new BusinessException("该预约已生成病历，无法删除");
        }

        if (appointment.getStatus() == AppointmentStatus.PENDING
                || appointment.getStatus() == AppointmentStatus.SIGNED_IN) {
            scheduleMapper.returnSlot(appointment.getScheduleId());
        }

        // 逻辑删除：设置为 DELETED 状态，而非物理删除
        appointment.setStatus(AppointmentStatus.DELETED);
        appointment.setCancelTime(LocalDateTime.now());
        appointmentMapper.updateById(appointment);
    }

    private Long findDoctorIdByUserId(Long userId) {
        var doctor = doctorMapper.selectOne(new LambdaQueryWrapper<cn.js.ccit.hospital.domain.entity.Doctor>()
                .eq(cn.js.ccit.hospital.domain.entity.Doctor::getUserId, userId));
        return doctor == null ? null : doctor.getId();
    }

    private boolean isAdmin(Long userId) {
        return userMapper.findRolesByUserId(userId).stream().anyMatch(r -> "ADMIN".equals(r.getCode()));
    }

    @Override
    public DoctorStatisticsDTO getDoctorStatistics(String doctorUsername) {
        User user = userMapper.findByUsername(doctorUsername);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        Long doctorId = findDoctorIdByUserId(user.getId());
        if (doctorId == null) {
            throw new BusinessException("医生信息不存在");
        }

        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.minusDays(today.getDayOfWeek().getValue() - 1);
        LocalDate monthStart = today.withDayOfMonth(1);

        LambdaQueryWrapper<Appointment> baseWrapper = new LambdaQueryWrapper<>();
        baseWrapper.eq(Appointment::getDoctorId, doctorId);

        LambdaQueryWrapper<Appointment> todayWrapper = baseWrapper.clone();
        todayWrapper.ge(Appointment::getCreatedAt, today.atStartOfDay());
        List<Appointment> todayList = appointmentMapper.selectList(todayWrapper);

        LambdaQueryWrapper<Appointment> weekWrapper = baseWrapper.clone();
        weekWrapper.ge(Appointment::getCreatedAt, weekStart.atStartOfDay());
        List<Appointment> weekList = appointmentMapper.selectList(weekWrapper);

        LambdaQueryWrapper<Appointment> monthWrapper = baseWrapper.clone();
        monthWrapper.ge(Appointment::getCreatedAt, monthStart.atStartOfDay());
        List<Appointment> monthList = appointmentMapper.selectList(monthWrapper);

        List<Appointment> allList = appointmentMapper.selectList(baseWrapper);
        Map<String, Long> statusDist = allList.stream()
                .collect(Collectors.groupingBy(
                        a -> a.getStatus() != null ? a.getStatus().name() : "UNKNOWN",
                        Collectors.counting()));

        Map<String, Long> periodDist = new HashMap<>();
        for (Appointment apt : allList) {
            Schedule schedule = scheduleMapper.selectById(apt.getScheduleId());
            if (schedule != null && schedule.getPeriod() != null) {
                periodDist.merge(schedule.getPeriod(), 1L, Long::sum);
            }
        }

        DoctorStatisticsDTO dto = new DoctorStatisticsDTO();
        dto.setTodayTotal((long) todayList.size());
        dto.setTodayPending(todayList.stream().filter(a -> a.getStatus() == AppointmentStatus.PENDING).count());
        dto.setTodaySignedIn(todayList.stream().filter(a -> a.getStatus() == AppointmentStatus.SIGNED_IN).count());
        dto.setTodayCompleted(todayList.stream().filter(a -> a.getStatus() == AppointmentStatus.COMPLETED).count());
        dto.setTodayCancelled(todayList.stream().filter(a -> a.getStatus() == AppointmentStatus.CANCELLED).count());
        dto.setWeekTotal((long) weekList.size());
        dto.setWeekCompleted(weekList.stream().filter(a -> a.getStatus() == AppointmentStatus.COMPLETED).count());
        dto.setMonthTotal((long) monthList.size());
        dto.setMonthCompleted(monthList.stream().filter(a -> a.getStatus() == AppointmentStatus.COMPLETED).count());
        dto.setStatusDistribution(statusDist);
        dto.setPeriodDistribution(periodDist);

        return dto;
    }
}
