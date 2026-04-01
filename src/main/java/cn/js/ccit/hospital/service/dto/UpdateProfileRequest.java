package cn.js.ccit.hospital.service.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateProfileRequest {
    @Size(max = 50, message = "姓名长度不能超过 50")
    private String realName;

    @Size(max = 20, message = "手机号长度不能超过 20")
    private String phone;

    @Pattern(regexp = "^$|^\\d{8,12}$", message = "学号必须是 8-12 位数字")
    private String studentNo;

    @Pattern(regexp = "^$|^[a-zA-Z0-9]{4,12}$", message = "工号必须是 4-12 位数字或字母")
    private String staffNo;

    private String avatarUrl;

    /** 前端传：MALE/FEMALE/OTHER */
    private String gender;

    private LocalDate birthday;

    @Size(max = 255, message = "简介长度不能超过 255")
    private String bio;
    
    // 学生扩展字段
    private String grade;
    private String major;
    private String className;
    
    // 教师扩展字段
    private String title;
    private String department;
}
