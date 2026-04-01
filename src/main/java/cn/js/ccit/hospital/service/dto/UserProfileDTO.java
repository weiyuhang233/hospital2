package cn.js.ccit.hospital.service.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class UserProfileDTO {
    private Long id;
    private String username;
    private String realName;
    private String phone;
    private String studentNo;
    private String staffNo;

    private String avatarUrl;

    /** 前端展示用：MALE/FEMALE/OTHER */
    private String gender;

    private LocalDate birthday;

    private String bio;

    private List<String> roles;
}
