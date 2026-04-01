package cn.js.ccit.hospital.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DoctorRequest {
    @NotBlank(message = "登录用户名不能为空")
    private String username;

    private String phone;

    private String staffNo;

    @NotNull(message = "科室ID不能为空")
    private Long deptId;

    @NotBlank(message = "姓名不能为空")
    private String name;

    private String title;

    private String intro;

    private Boolean enabled;
}
