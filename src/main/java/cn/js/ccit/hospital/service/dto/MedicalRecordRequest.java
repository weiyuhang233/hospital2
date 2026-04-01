package cn.js.ccit.hospital.service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class MedicalRecordRequest {
    @NotNull(message = "预约ID不能为空")
    private Long appointmentId;

    private String diagnosis;

    // 该字段将不再使用，由 prescriptionItems 代替
    @Deprecated
    private String prescription;

    private String advice;

    private String attachments;

    @Valid
    private List<PrescriptionItemRequest> prescriptionItems;
}
