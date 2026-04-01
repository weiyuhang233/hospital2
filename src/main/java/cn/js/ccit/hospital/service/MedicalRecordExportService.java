package cn.js.ccit.hospital.service;

public interface MedicalRecordExportService {

    byte[] exportWordByAppointmentId(Long appointmentId, String username);
}
