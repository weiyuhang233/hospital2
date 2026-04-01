package cn.js.ccit.hospital.service;

import cn.js.ccit.hospital.domain.entity.Doctor;
import cn.js.ccit.hospital.service.dto.DoctorDetailDTO;
import cn.js.ccit.hospital.service.dto.DoctorListDTO;
import cn.js.ccit.hospital.service.dto.DoctorRequest;
import cn.js.ccit.hospital.service.dto.DoctorUpdateRequest;
import com.baomidou.mybatisplus.core.metadata.IPage;

public interface DoctorService {
    IPage<DoctorListDTO> page(Long deptId, Boolean enabled, String keyword, long pageNo, long pageSize);

    Long create(DoctorRequest request);

    void update(Long id, DoctorUpdateRequest request);

    void changeEnabled(Long id, Boolean enabled);

    Doctor getByUsername(String username);

    /**
     * 获取医生详情，包含科室名、头像信息以及未来排班概览
     */
    DoctorDetailDTO getDetail(Long id);

    void delete(Long id);
}
