package cn.js.ccit.hospital.service.dto;

import cn.js.ccit.hospital.domain.entity.MedicalRecord;
import lombok.Data;

import java.util.List;

@Data
public class PatientDetailDTO {
    private PatientDTO user;
    private List<PatientAppointmentDTO> appointments;
    private List<MedicalRecord> records;
}
