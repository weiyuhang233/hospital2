package cn.js.ccit.hospital.service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DeptRequest {
    @NotBlank(message = "科室名称不能为空")
    private String name;
    private String description;
    private Boolean enabled;
    private Integer sort;
}
