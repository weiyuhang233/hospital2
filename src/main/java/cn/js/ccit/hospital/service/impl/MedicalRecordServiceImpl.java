package cn.js.ccit.hospital.service.impl;

import cn.js.ccit.hospital.common.exception.BusinessException;
import cn.js.ccit.hospital.common.security.AesEncryptor;
import cn.js.ccit.hospital.domain.entity.Appointment;
import cn.js.ccit.hospital.domain.entity.Doctor;
import cn.js.ccit.hospital.domain.entity.MedicalRecord;
import cn.js.ccit.hospital.domain.entity.PrescriptionItem;
import cn.js.ccit.hospital.domain.entity.User;
import cn.js.ccit.hospital.domain.enums.AppointmentStatus;
import cn.js.ccit.hospital.mapper.AppointmentMapper;
import cn.js.ccit.hospital.mapper.DoctorMapper;
import cn.js.ccit.hospital.mapper.MedicalRecordMapper;
import cn.js.ccit.hospital.mapper.UserMapper;
import cn.js.ccit.hospital.service.MedicalRecordService;
import cn.js.ccit.hospital.service.PrescriptionService;
import cn.js.ccit.hospital.service.dto.MedicalRecordDTO;
import cn.js.ccit.hospital.service.dto.MedicalRecordRequest;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicalRecordServiceImpl implements MedicalRecordService {

    private final MedicalRecordMapper medicalRecordMapper;
    private final AppointmentMapper appointmentMapper;
    private final DoctorMapper doctorMapper;
    private final UserMapper userMapper;
    private final PrescriptionService prescriptionService;
    private final AesEncryptor aesEncryptor;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long upsert(MedicalRecordRequest request, String doctorUsername) {
        User doctorUser = userMapper.findByUsername(doctorUsername);
        if (doctorUser == null) {
            throw new BusinessException("医生用户不存在");
        }
        Doctor doctor = doctorMapper.selectOne(new LambdaQueryWrapper<Doctor>().eq(Doctor::getUserId, doctorUser.getId()));
        if (doctor == null) {
            throw new BusinessException("医生信息不存在");
        }
        Appointment appointment = appointmentMapper.selectById(request.getAppointmentId());
        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }
        if (!appointment.getDoctorId().equals(doctor.getId())) {
            throw new BusinessException("无权操作该预约病历");
        }
        // 白名单校验：只允许已签到或已完成的预约录入病历
        if (!java.util.List.of(AppointmentStatus.SIGNED_IN, AppointmentStatus.COMPLETED).contains(appointment.getStatus())) {
            throw new BusinessException("患者未签到或预约已失效，不可录入病历");
        }

        MedicalRecord record = medicalRecordMapper.selectOne(
                new LambdaQueryWrapper<MedicalRecord>().eq(MedicalRecord::getAppointmentId, request.getAppointmentId()));
        if (record == null) {
            record = new MedicalRecord();
            record.setAppointmentId(request.getAppointmentId());
            record.setDoctorId(doctor.getId());
            record.setUserId(appointment.getUserId());
        }
        record.setDiagnosis(aesEncryptor.encrypt(request.getDiagnosis()));
        record.setAdvice(aesEncryptor.encrypt(request.getAdvice()));
        record.setAttachments(aesEncryptor.encrypt(request.getAttachments()));

        if (record.getId() == null) {
            medicalRecordMapper.insert(record);
        } else {
            medicalRecordMapper.updateById(record);
        }

        prescriptionService.replaceItems(record.getId(), request.getPrescriptionItems());

        if (appointment.getStatus() == AppointmentStatus.SIGNED_IN) {
            appointment.setStatus(AppointmentStatus.COMPLETED);
            appointment.setFinishTime(LocalDateTime.now());
            appointmentMapper.updateById(appointment);
        }
        return record.getId();
    }

    @Override
    public MedicalRecordDTO getByAppointment(Long appointmentId, String username) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        Appointment appointment = appointmentMapper.selectById(appointmentId);
        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }
        boolean isAdmin = userMapper.findRolesByUserId(user.getId()).stream().anyMatch(r -> "ADMIN".equals(r.getCode()));
        boolean isOwner = appointment.getUserId().equals(user.getId());
        boolean isDoctor = false;
        if (!isAdmin && !isOwner) {
            Doctor doctor = doctorMapper.selectOne(new LambdaQueryWrapper<Doctor>().eq(Doctor::getUserId, user.getId()));
            if (doctor != null && appointment.getDoctorId().equals(doctor.getId())) {
                isDoctor = true;
            }
        }
        if (!(isAdmin || isOwner || isDoctor)) {
            throw new BusinessException("无权查看该病历");
        }
        MedicalRecord record = medicalRecordMapper.selectOne(
                new LambdaQueryWrapper<MedicalRecord>().eq(MedicalRecord::getAppointmentId, appointmentId));
        if (record == null) {
            return null;
        }
        List<PrescriptionItem> items = prescriptionService.listByRecordId(record.getId());
        return MedicalRecordDTO.builder()
                .id(record.getId())
                .appointmentId(record.getAppointmentId())
                .doctorId(record.getDoctorId())
                .userId(record.getUserId())
                .diagnosis(aesEncryptor.decrypt(record.getDiagnosis()))
                .advice(aesEncryptor.decrypt(record.getAdvice()))
                .attachments(aesEncryptor.decrypt(record.getAttachments()))
                .createdAt(record.getCreatedAt())
                .updatedAt(record.getUpdatedAt())
                .prescriptionItems(items)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByAppointment(Long appointmentId, String username) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        Appointment appointment = appointmentMapper.selectById(appointmentId);
        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }

        boolean isAdmin = userMapper.findRolesByUserId(user.getId()).stream().anyMatch(r -> "ADMIN".equals(r.getCode()));
        boolean isDoctor = false;
        if (!isAdmin) {
            Doctor doctor = doctorMapper.selectOne(new LambdaQueryWrapper<Doctor>().eq(Doctor::getUserId, user.getId()));
            if (doctor != null && appointment.getDoctorId().equals(doctor.getId())) {
                isDoctor = true;
            }
        }
        if (!(isAdmin || isDoctor)) {
            throw new BusinessException("无权删除该病历");
        }

        MedicalRecord record = medicalRecordMapper.selectOne(new LambdaQueryWrapper<MedicalRecord>()
                .eq(MedicalRecord::getAppointmentId, appointmentId));
        if (record == null) {
            throw new BusinessException("病历不存在");
        }

        // 删除病历（处方明细表外键为 ON DELETE CASCADE，会自动删除明细）
        medicalRecordMapper.deleteById(record.getId());

        // 按你选择的策略A：若预约已完成，则回退为已签到
        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            appointment.setStatus(AppointmentStatus.SIGNED_IN);
            appointment.setFinishTime(null);
            appointmentMapper.updateById(appointment);
        }
    }
}
