package cn.js.ccit.hospital.controller;

import cn.js.ccit.hospital.common.model.ApiResponse;
import cn.js.ccit.hospital.service.UserService;
import cn.js.ccit.hospital.service.dto.LoginRequest;
import cn.js.ccit.hospital.service.dto.LoginResponse;
import cn.js.ccit.hospital.service.dto.RegisterRequest;
import cn.js.ccit.hospital.service.dto.RegisterResult;
import cn.js.ccit.hospital.service.dto.UpdateProfileRequest;
import cn.js.ccit.hospital.service.dto.ChangePasswordRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "认证", description = "登录、注册、个人信息")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    @Operation(summary = "注册用户")
    public ApiResponse<RegisterResult> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.ok("注册成功", userService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "登录并获取Token")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(userService.login(request));
    }

    @GetMapping("/me")
    @Operation(summary = "获取当前用户信息")
    public ApiResponse<?> me() {
        String username = org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication().getName();
        return ApiResponse.ok(userService.currentProfile(username));
    }

    @PutMapping("/profile")
    @Operation(summary = "更新个人信息")
    public ApiResponse<Void> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        String username = org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication().getName();
        userService.updateProfile(username, request);
        return ApiResponse.ok("更新成功", null);
    }

    @PutMapping("/password")
    @Operation(summary = "修改密码")
    public ApiResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        String username = org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication().getName();
        userService.changePassword(username, request);
        return ApiResponse.ok("密码修改成功", null);
    }
}
