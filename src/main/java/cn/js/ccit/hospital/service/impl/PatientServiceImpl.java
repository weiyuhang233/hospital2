package cn.js.ccit.hospital.service.impl;

import cn.js.ccit.hospital.common.exception.BusinessException;
import cn.js.ccit.hospital.domain.entity.Appointment;
import cn.js.ccit.hospital.domain.entity.MedicalRecord;
import cn.js.ccit.hospital.domain.entity.Schedule;
import cn.js.ccit.hospital.domain.entity.StudentProfile;
import cn.js.ccit.hospital.domain.entity.User;
import cn.js.ccit.hospital.domain.entity.UserRole;
import cn.js.ccit.hospital.mapper.AppointmentMapper;
import cn.js.ccit.hospital.mapper.MedicalRecordMapper;
import cn.js.ccit.hospital.mapper.ScheduleMapper;
import cn.js.ccit.hospital.mapper.StudentProfileMapper;
import cn.js.ccit.hospital.mapper.UserDetailMapper;
import cn.js.ccit.hospital.mapper.UserMapper;
import cn.js.ccit.hospital.mapper.UserRoleMapper;
import cn.js.ccit.hospital.service.DoctorService;
import cn.js.ccit.hospital.service.PatientService;
import cn.js.ccit.hospital.service.dto.PatientAppointmentDTO;
import cn.js.ccit.hospital.service.dto.PatientDTO;
import cn.js.ccit.hospital.service.dto.PatientDetailDTO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService {

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final UserDetailMapper userDetailMapper;
    private final StudentProfileMapper studentProfileMapper;
    private final AppointmentMapper appointmentMapper;
    private final MedicalRecordMapper medicalRecordMapper;
    private final ScheduleMapper scheduleMapper;
    private final DoctorService doctorService;

    @Override
    public Page<PatientDTO> pagePatients(long pageNo, long pageSize, String keyword, String doctorUsername) {
        Long doctorId = doctorService.getByUsername(doctorUsername).getId();

        List<Appointment> appts = appointmentMapper.selectList(new LambdaQueryWrapper<Appointment>()
                .select(Appointment::getUserId)
                .eq(Appointment::getDoctorId, doctorId)
                .in(Appointment::getStatus, cn.js.ccit.hospital.domain.enums.AppointmentStatus.SIGNED_IN,
                        cn.js.ccit.hospital.domain.enums.AppointmentStatus.COMPLETED)
                .groupBy(Appointment::getUserId));

        List<Long> userIds = appts.stream().map(Appointment::getUserId).distinct().collect(Collectors.toList());
        if (userIds.isEmpty()) {
            return new Page<>(pageNo, pageSize, 0);
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(User::getId, userIds);

        if (StringUtils.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(User::getRealName, keyword)
                    .or().like(User::getUsername, keyword)
                    .or().like(User::getPhone, keyword));
        }

        Page<User> userPage = userMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);

        Page<PatientDTO> dtoPage = new Page<>(userPage.getCurrent(), userPage.getSize(), userPage.getTotal());
        List<PatientDTO> dtoList = userPage.getRecords().stream().map(this::toPatientDTO).collect(Collectors.toList());
        dtoPage.setRecords(dtoList);

        return dtoPage;
    }

    @Override
    public PatientDetailDTO getPatientDetail(Long userId, String doctorUsername) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return null;
        }

        Long doctorId = doctorService.getByUsername(doctorUsername).getId();

        Long cnt = appointmentMapper.selectCount(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getDoctorId, doctorId)
                .eq(Appointment::getUserId, userId)
                .in(Appointment::getStatus, cn.js.ccit.hospital.domain.enums.AppointmentStatus.SIGNED_IN,
                        cn.js.ccit.hospital.domain.enums.AppointmentStatus.COMPLETED));
        if (cnt == null || cnt <= 0) {
            return null;
        }

        PatientDTO patientDTO = toPatientDTO(user);

        List<Appointment> appointments = appointmentMapper.selectList(
                new LambdaQueryWrapper<Appointment>()
                        .eq(Appointment::getUserId, userId)
                        .eq(Appointment::getDoctorId, doctorId)
                        .orderByDesc(Appointment::getCreatedAt)
        );

        List<PatientAppointmentDTO> apptDtos = appointments.stream().map(this::toPatientAppointmentDTO).collect(Collectors.toList());

        List<MedicalRecord> records = medicalRecordMapper.selectList(
                new LambdaQueryWrapper<MedicalRecord>()
                        .eq(MedicalRecord::getUserId, userId)
                        .eq(MedicalRecord::getDoctorId, doctorId)
                        .orderByDesc(MedicalRecord::getCreatedAt)
        );

        PatientDetailDTO detailDTO = new PatientDetailDTO();
        detailDTO.setUser(patientDTO);
        detailDTO.setAppointments(apptDtos);
        detailDTO.setRecords(records);

        return detailDTO;
    }

    @Override
    public Page<PatientDTO> pageAllPatients(long pageNo, long pageSize, String keyword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.inSql(User::getId, "SELECT ur.user_id FROM t_user_role ur JOIN t_role r ON ur.role_id = r.id WHERE r.code = 'STUDENT'");
        if (StringUtils.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(User::getRealName, keyword)
                    .or().like(User::getUsername, keyword)
                    .or().like(User::getPhone, keyword));
        }
        wrapper.orderByDesc(User::getId);

        Page<User> userPage = userMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);

        Page<PatientDTO> dtoPage = new Page<>(userPage.getCurrent(), userPage.getSize(), userPage.getTotal());
        dtoPage.setRecords(userPage.getRecords().stream().map(this::toPatientDTO).collect(Collectors.toList()));

        return dtoPage;
    }

    @Override
    public PatientDetailDTO getPatientDetailForAdmin(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return null;
        }

        PatientDTO patientDTO = toPatientDTO(user);

        List<Appointment> appointments = appointmentMapper.selectList(
                new LambdaQueryWrapper<Appointment>()
                        .eq(Appointment::getUserId, userId)
                        .orderByDesc(Appointment::getCreatedAt)
        );

        List<PatientAppointmentDTO> apptDtos = appointments.stream().map(this::toPatientAppointmentDTO).collect(Collectors.toList());

        List<MedicalRecord> records = medicalRecordMapper.selectList(
                new LambdaQueryWrapper<MedicalRecord>()
                        .eq(MedicalRecord::getUserId, userId)
                        .orderByDesc(MedicalRecord::getCreatedAt)
        );

        PatientDetailDTO detailDTO = new PatientDetailDTO();
        detailDTO.setUser(patientDTO);
        detailDTO.setAppointments(apptDtos);
        detailDTO.setRecords(records);

        return detailDTO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePatient(Long userId) {
        // 只允许删除 STUDENT
        Long studentRoleCount = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getId, userId)
                .inSql(User::getId, "SELECT ur.user_id FROM t_user_role ur JOIN t_role r ON ur.role_id = r.id WHERE r.code = 'STUDENT'"));
        if (studentRoleCount == null || studentRoleCount <= 0) {
            throw new BusinessException("只能删除学生患者");
        }

        Appointment blockingAppointment = appointmentMapper.selectOne(new LambdaQueryWrapper<Appointment>().eq(Appointment::getUserId, userId).last("LIMIT 1"));
        if (blockingAppointment != null) {
            throw new BusinessException("该患者存在预约记录 (ID: " + blockingAppointment.getId() + ")，无法删除");
        }

        MedicalRecord blockingRecord = medicalRecordMapper.selectOne(new LambdaQueryWrapper<MedicalRecord>().eq(MedicalRecord::getUserId, userId).last("LIMIT 1"));
        if (blockingRecord != null) {
            throw new BusinessException("该患者存在病历记录 (ID: " + blockingRecord.getId() + ")，无法删除");
        }

        userRoleMapper.delete(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId));
        userDetailMapper.delete(new LambdaQueryWrapper<cn.js.ccit.hospital.domain.entity.UserDetail>().eq(cn.js.ccit.hospital.domain.entity.UserDetail::getUserId, userId));
        userMapper.deleteById(userId);
    }

    private PatientDTO toPatientDTO(User user) {
        PatientDTO dto = new PatientDTO();
        dto.setUserId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setRealName(user.getRealName());
        dto.setPhone(user.getPhone());
        
        // 查询学生档案获取学号
        StudentProfile studentProfile = studentProfileMapper.selectOne(
            new LambdaQueryWrapper<StudentProfile>().eq(StudentProfile::getUserId, user.getId())
        );
        if (studentProfile != null) {
            dto.setStudentNo(studentProfile.getStudentNo());
        }
        
        return dto;
    }

    private PatientAppointmentDTO toPatientAppointmentDTO(Appointment a) {
        PatientAppointmentDTO dto = new PatientAppointmentDTO();
        dto.setId(a.getId());
        dto.setStatus(a.getStatus() != null ? a.getStatus().name() : null);
        dto.setScheduleId(a.getScheduleId());
        dto.setCreatedAt(a.getCreatedAt());
        dto.setSignTime(a.getSignTime());
        dto.setFinishTime(a.getFinishTime());

        if (a.getScheduleId() != null) {
            Schedule s = scheduleMapper.selectById(a.getScheduleId());
            if (s != null) {
                dto.setScheduleDate(s.getScheduleDate());
                dto.setPeriod(s.getPeriod());
                dto.setStartTime(s.getStartTime());
                dto.setEndTime(s.getEndTime());
            }
        }
        return dto;
    }
}
