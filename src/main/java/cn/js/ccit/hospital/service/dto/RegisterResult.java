package cn.js.ccit.hospital.service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 注册结果 DTO。
 * userId: 新建用户ID
 * needCompleteProfile: 医生角色且未创建医生档案时为 true
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterResult {
    private Long userId;
    private Boolean needCompleteProfile;
}
