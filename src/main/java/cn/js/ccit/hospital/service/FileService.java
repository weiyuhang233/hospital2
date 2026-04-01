package cn.js.ccit.hospital.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileService {
    /**
     * 上传用户头像到OSS
     * @param file 头像文件
     * @param username 用户名
     * @return 头像URL
     */
    String uploadAvatar(MultipartFile file, String username);
}