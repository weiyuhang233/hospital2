package cn.js.ccit.hospital.service.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PatientDTO {
    private Long userId;
    private String username;
    private String realName;
    private String studentNo;
    private String phone;
    private LocalDateTime lastVisitTime;
}
