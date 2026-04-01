package cn.js.ccit.hospital.service.impl;

import cn.js.ccit.hospital.common.exception.BusinessException;
import cn.js.ccit.hospital.domain.entity.Appointment;
import cn.js.ccit.hospital.domain.entity.Doctor;
import cn.js.ccit.hospital.domain.entity.Schedule;
import cn.js.ccit.hospital.domain.entity.User;
import cn.js.ccit.hospital.domain.enums.AppointmentStatus;
import cn.js.ccit.hospital.domain.enums.ScheduleStatus;
import cn.js.ccit.hospital.mapper.AppointmentMapper;
import cn.js.ccit.hospital.mapper.DeptMapper;
import cn.js.ccit.hospital.mapper.DoctorMapper;
import cn.js.ccit.hospital.mapper.ScheduleMapper;
import cn.js.ccit.hospital.mapper.UserMapper;
import cn.js.ccit.hospital.service.ScheduleService;
import cn.js.ccit.hospital.service.dto.ScheduleRequest;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ScheduleServiceImpl implements ScheduleService {

    private final ScheduleMapper scheduleMapper;
    private final DoctorMapper doctorMapper;
    private final DeptMapper deptMapper;
    private final AppointmentMapper appointmentMapper;
    private final UserMapper userMapper;

    @Override
    public Page<Schedule> page(Long doctorId, Long deptId, LocalDate startDate, LocalDate endDate, String period, ScheduleStatus status, long pageNo, long pageSize) {
        LambdaQueryWrapper<Schedule> wrapper = new LambdaQueryWrapper<>();
        if (doctorId != null) {
            wrapper.eq(Schedule::getDoctorId, doctorId);
        }
        if (deptId != null) {
            wrapper.eq(Schedule::getDeptId, deptId);
        }
        if (startDate != null) {
            wrapper.ge(Schedule::getScheduleDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(Schedule::getScheduleDate, endDate);
        }
        if (StringUtils.hasText(period)) {
            wrapper.eq(Schedule::getPeriod, period);
        }
        if (status != null) {
            wrapper.eq(Schedule::getStatus, status);
        }
        wrapper.orderByDesc(Schedule::getScheduleDate).orderByAsc(Schedule::getPeriod);
        Page<Schedule> page = new Page<>(pageNo, pageSize);
        return scheduleMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(ScheduleRequest request) {
        validateDoctorAndDept(request.getDoctorId(), request.getDeptId());
        Schedule existed = scheduleMapper.selectOne(new LambdaQueryWrapper<Schedule>()
                .eq(Schedule::getDoctorId, request.getDoctorId())
                .eq(Schedule::getScheduleDate, request.getScheduleDate())
                .eq(Schedule::getPeriod, request.getPeriod()));
        if (existed != null) {
            throw new BusinessException("该医生该日该班次已存在排班");
        }
        Schedule schedule = new Schedule();
        schedule.setDoctorId(request.getDoctorId());
        schedule.setDeptId(request.getDeptId());
        schedule.setScheduleDate(request.getScheduleDate());
        schedule.setPeriod(request.getPeriod());
        schedule.setStartTime(request.getStartTime());
        schedule.setEndTime(request.getEndTime());
        schedule.setTotalSlots(request.getTotalSlots());
        schedule.setRemainingSlots(request.getTotalSlots());
        schedule.setVersion(0);
        schedule.setStatus(request.getStatus() == null ? ScheduleStatus.OPEN : request.getStatus());
        schedule.setSignDeadline(request.getSignDeadline());
        scheduleMapper.insert(schedule);
        return schedule.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, ScheduleRequest request) {
        Schedule schedule = scheduleMapper.selectById(id);
        if (schedule == null) {
            throw new BusinessException("排班不存在");
        }
        validateDoctorAndDept(request.getDoctorId(), request.getDeptId());
        Schedule dup = scheduleMapper.selectOne(new LambdaQueryWrapper<Schedule>()
                .eq(Schedule::getDoctorId, request.getDoctorId())
                .eq(Schedule::getScheduleDate, request.getScheduleDate())
                .eq(Schedule::getPeriod, request.getPeriod())
                .ne(Schedule::getId, id));
        if (dup != null) {
            throw new BusinessException("该医生该日该班次已存在排班");
        }
        
        // 防超卖逻辑：计算已预约人数，确保新总号源不小于已预约人数
        int bookedCount = schedule.getTotalSlots() - schedule.getRemainingSlots();
        if (request.getTotalSlots() < bookedCount) {
            throw new BusinessException("修改失败：新总号源不能小于当前已预约人数（" + bookedCount + "人）");
        }
        
        schedule.setDoctorId(request.getDoctorId());
        schedule.setDeptId(request.getDeptId());
        schedule.setScheduleDate(request.getScheduleDate());
        schedule.setPeriod(request.getPeriod());
        schedule.setStartTime(request.getStartTime());
        schedule.setEndTime(request.getEndTime());
        schedule.setTotalSlots(request.getTotalSlots());
        schedule.setRemainingSlots(request.getTotalSlots() - bookedCount);
        if (request.getStatus() != null) {
            schedule.setStatus(request.getStatus());
        }
        schedule.setSignDeadline(request.getSignDeadline());
        scheduleMapper.updateById(schedule);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long id, ScheduleStatus status) {
        Schedule schedule = scheduleMapper.selectById(id);
        if (schedule == null) {
            throw new BusinessException("排班不存在");
        }
        schedule.setStatus(status);
        scheduleMapper.updateById(schedule);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, String username) {
        Schedule schedule = scheduleMapper.selectById(id);
        if (schedule == null) {
            throw new BusinessException("排班不存在");
        }

        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        boolean isAdmin = userMapper.findRolesByUserId(user.getId()).stream().anyMatch(r -> "ADMIN".equals(r.getCode()));
        if (!isAdmin) {
            Doctor doctor = doctorMapper.selectOne(new LambdaQueryWrapper<Doctor>().eq(Doctor::getUserId, user.getId()));
            if (doctor == null || !doctor.getId().equals(schedule.getDoctorId())) {
                throw new BusinessException("无权删除该排班");
            }
        }

        Long appointmentCount = appointmentMapper.selectCount(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getScheduleId, id)
                .in(Appointment::getStatus, AppointmentStatus.PENDING, AppointmentStatus.SIGNED_IN, AppointmentStatus.COMPLETED));
        if (appointmentCount != null && appointmentCount > 0) {
            throw new BusinessException("该排班已有关联预约，无法删除");
        }

        scheduleMapper.deleteById(id);
    }

    private void validateDoctorAndDept(Long doctorId, Long deptId) {
        Doctor doctor = doctorMapper.selectById(doctorId);
        if (doctor == null) {
            throw new BusinessException("医生不存在");
        }
        if (!doctor.getDeptId().equals(deptId)) {
            throw new BusinessException("医生所属科室与排班科室不一致");
        }
        if (deptMapper.selectById(deptId) == null) {
            throw new BusinessException("科室不存在");
        }
    }
}
