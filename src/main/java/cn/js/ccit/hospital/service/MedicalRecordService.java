package cn.js.ccit.hospital.service;

import cn.js.ccit.hospital.service.dto.MedicalRecordDTO;
import cn.js.ccit.hospital.service.dto.MedicalRecordRequest;

public interface MedicalRecordService {

    Long upsert(MedicalRecordRequest request, String doctorUsername);

    MedicalRecordDTO getByAppointment(Long appointmentId, String username);

    void deleteByAppointment(Long appointmentId, String username);
}
