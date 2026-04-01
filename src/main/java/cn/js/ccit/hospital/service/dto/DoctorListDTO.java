package cn.js.ccit.hospital.service.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DoctorListDTO {
    private Long id;
    private Long deptId;
    private String name;
    private String title;
    private String intro;
    private Boolean enabled;
    private String avatarUrl;
}
