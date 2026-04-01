package cn.js.ccit.hospital.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, message = "密码至少 6 位")
    private String password;

    @NotBlank(message = "姓名不能为空")
    private String realName;

    private String phone;
    
    @Pattern(regexp = "^$|^\\d{8,12}$", message = "学号必须是 8-12 位数字")
    private String studentNo;

    @Pattern(regexp = "^$|^[a-zA-Z0-9]{4,12}$", message = "工号必须是 4-12 位数字或字母")
    private String staffNo;

    /**
     * 角色编码：ADMIN/DOCTOR/STUDENT/TEACHER
     */
    @NotBlank(message = "角色编码不能为空")
    private String roleCode;
    
    // 学生扩展字段
    private String grade;
    private String major;
    private String className;
    
    // 教师扩展字段
    private String title;
    private String department;
}
