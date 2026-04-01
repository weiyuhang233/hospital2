package cn.js.ccit.hospital.service.dto;

import cn.js.ccit.hospital.domain.entity.PrescriptionItem;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class MedicalRecordDTO {
    private Long id;
    private Long appointmentId;
    private Long doctorId;
    private Long userId;
    private String diagnosis;
    private String advice;
    private String attachments;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<PrescriptionItem> prescriptionItems;
}
