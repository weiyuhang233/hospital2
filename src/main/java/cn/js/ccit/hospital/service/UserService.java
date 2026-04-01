package cn.js.ccit.hospital.service;

import cn.js.ccit.hospital.domain.entity.User;
import cn.js.ccit.hospital.service.dto.LoginRequest;
import cn.js.ccit.hospital.service.dto.LoginResponse;
import cn.js.ccit.hospital.service.dto.RegisterRequest;
import cn.js.ccit.hospital.service.dto.RegisterResult;
import cn.js.ccit.hospital.service.dto.UpdateProfileRequest;
import cn.js.ccit.hospital.service.dto.ChangePasswordRequest;
import cn.js.ccit.hospital.service.dto.UserProfileDTO;

public interface UserService {

    /**
     * 用户注册（师生/医生/管理员）
     */
    RegisterResult register(RegisterRequest request);

    /**
     * 登录并生成 JWT
     */
    LoginResponse login(LoginRequest request);

    /**
     * 获取当前用户信息
     */
    UserProfileDTO currentProfile(String username);

    /**
     * 根据用户名查询实体
     */
    User findByUsername(String username);

    /**
     * 更新个人信息
     */
    void updateProfile(String username, UpdateProfileRequest request);

    /**
     * 修改密码
     */
    void changePassword(String username, ChangePasswordRequest request);
}
