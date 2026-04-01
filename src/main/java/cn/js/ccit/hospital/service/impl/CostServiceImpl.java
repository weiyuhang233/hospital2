package cn.js.ccit.hospital.service.impl;

import cn.js.ccit.hospital.common.exception.BusinessException;
import cn.js.ccit.hospital.domain.entity.*;
import cn.js.ccit.hospital.mapper.*;
import cn.js.ccit.hospital.service.CostService;
import cn.js.ccit.hospital.service.PrescriptionService;
import cn.js.ccit.hospital.service.dto.AppointmentCostDTO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CostServiceImpl implements CostService {

    private final AppointmentMapper appointmentMapper;
    private final ScheduleMapper scheduleMapper;
    private final MedicalRecordMapper medicalRecordMapper;
    private final PrescriptionService prescriptionService;
    private final DrugMapper drugMapper;
    private final UserMapper userMapper;
    private final DoctorMapper doctorMapper;

    @Override
    public AppointmentCostDTO calculateCost(Long appointmentId, String username) {
        // 1. 权限校验
        Appointment appointment = appointmentMapper.selectById(appointmentId);
        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }
        checkPermission(appointment, username);

        // 2. 获取挂号费
        Schedule schedule = scheduleMapper.selectById(appointment.getScheduleId());
        BigDecimal registrationFee = (schedule != null && schedule.getRegistrationFee() != null)
                ? schedule.getRegistrationFee()
                : BigDecimal.ZERO;

        // 3. 计算药品费
        BigDecimal drugFee = BigDecimal.ZERO;
        List<AppointmentCostDTO.PricedPrescriptionItem> pricedItems = new ArrayList<>();

        MedicalRecord record = medicalRecordMapper.selectOne(
                new LambdaQueryWrapper<MedicalRecord>().eq(MedicalRecord::getAppointmentId, appointmentId));

        if (record != null) {
            List<PrescriptionItem> prescriptionItems = prescriptionService.listByRecordId(record.getId());
            for (PrescriptionItem item : prescriptionItems) {
                Drug drug = drugMapper.selectById(item.getDrugId());
                BigDecimal unitPrice = (drug != null && drug.getPrice() != null) ? drug.getPrice() : BigDecimal.ZERO;
                BigDecimal itemTotal = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()));
                drugFee = drugFee.add(itemTotal);

                pricedItems.add(AppointmentCostDTO.PricedPrescriptionItem.builder()
                        .drugNameSnapshot(item.getDrugNameSnapshot())
                        .quantity(item.getQuantity())
                        .unitPrice(unitPrice)
                        .itemTotal(itemTotal)
                        .build());
            }
        }

        // 4. 构建返回结果
        return AppointmentCostDTO.builder()
                .registrationFee(registrationFee)
                .drugFee(drugFee)
                .totalFee(registrationFee.add(drugFee))
                .prescriptionItems(pricedItems)
                .build();
    }

    private void checkPermission(Appointment appointment, String username) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        boolean isAdmin = userMapper.findRolesByUserId(user.getId()).stream().anyMatch(r -> "ADMIN".equals(r.getCode()));
        if (isAdmin) return; // 管理员有权查看

        boolean isOwner = appointment.getUserId().equals(user.getId());
        if (isOwner) return; // 患者本人有权查看

        Doctor doctor = doctorMapper.selectOne(new LambdaQueryWrapper<Doctor>().eq(Doctor::getUserId, user.getId()));
        boolean isDoctor = (doctor != null && appointment.getDoctorId().equals(doctor.getId()));
        if (isDoctor) return; // 预约的医生有权查看

        throw new BusinessException("无权查看该预约的费用");
    }
}
