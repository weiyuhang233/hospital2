package cn.js.ccit.hospital.controller;

import cn.js.ccit.hospital.common.model.ApiResponse;
import cn.js.ccit.hospital.service.FileService;
import cn.js.ccit.hospital.service.UserService;
import cn.js.ccit.hospital.service.dto.UpdateProfileRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/profile")
@Tag(name = "个人信息", description = "个人信息、头像上传")
@RequiredArgsConstructor
public class ProfileController {

    private final FileService fileService;
    private final UserService userService;

    @PostMapping("/avatar")
    @Operation(summary = "上传头像（OSS）")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<Void> uploadAvatar(@RequestParam("file") MultipartFile file) {
        String username = org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication().getName();

        String url = fileService.uploadAvatar(file, username);

        UpdateProfileRequest req = new UpdateProfileRequest();
        req.setAvatarUrl(url);
        userService.updateProfile(username, req);

        return ApiResponse.ok("头像上传成功", null);
    }
}
