package cn.js.ccit.hospital.service;

import cn.js.ccit.hospital.service.dto.PatientDTO;
import cn.js.ccit.hospital.service.dto.PatientDetailDTO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

public interface PatientService {

    Page<PatientDTO> pagePatients(long pageNo, long pageSize, String keyword, String doctorUsername);

    PatientDetailDTO getPatientDetail(Long userId, String doctorUsername);

    Page<PatientDTO> pageAllPatients(long pageNo, long pageSize, String keyword);

    PatientDetailDTO getPatientDetailForAdmin(Long userId);

    void deletePatient(Long userId);
}
