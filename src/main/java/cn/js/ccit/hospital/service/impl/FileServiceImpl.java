package cn.js.ccit.hospital.service.impl;

import cn.js.ccit.hospital.common.exception.BusinessException;
import cn.js.ccit.hospital.config.OssProperties;
import cn.js.ccit.hospital.domain.entity.User;
import cn.js.ccit.hospital.mapper.UserMapper;
import cn.js.ccit.hospital.service.FileService;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.ObjectMetadata;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private static final long MAX_AVATAR_SIZE = 2L * 1024 * 1024;
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/png",
            "image/jpeg",
            "image/jpg",
            "image/gif",
            "image/webp"
    );

    private final OssProperties ossProperties;
    private final UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String uploadAvatar(MultipartFile file, String username) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择头像文件");
        }
        if (file.getSize() > MAX_AVATAR_SIZE) {
            throw new BusinessException("头像大小不能超过2MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new BusinessException("头像格式不支持，请上传png/jpg/jpeg/gif/webp");
        }

        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        String ext = guessExt(contentType, file.getOriginalFilename());
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String key = "avatars/" + user.getId() + "/" + time + "_" + UUID.randomUUID().toString().replace("-", "") + ext;

        OSS client = null;
        try (InputStream in = file.getInputStream()) {
            client = new OSSClientBuilder().build(
                    normalizeEndpoint(ossProperties.getEndpoint()),
                    ossProperties.getAccessKeyId(),
                    ossProperties.getAccessKeySecret()
            );

            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(contentType);
            metadata.setContentLength(file.getSize());

            client.putObject(ossProperties.getBucket(), key, in, metadata);
        } catch (Exception e) {
            throw new BusinessException("头像上传失败：" + e.getMessage());
        } finally {
            if (client != null) {
                client.shutdown();
            }
        }

        String baseUrl = ossProperties.getPublicBaseUrl();
        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = "https://" + ossProperties.getBucket() + "." + ossProperties.getEndpoint().replace("https://", "").replace("http://", "");
        }
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
        return baseUrl + "/" + key;
    }

    private String normalizeEndpoint(String endpoint) {
        if (endpoint == null) {
            return null;
        }
        String e = endpoint.trim();
        if (e.startsWith("https://")) {
            e = e.substring("https://".length());
        } else if (e.startsWith("http://")) {
            e = e.substring("http://".length());
        }
        return e;
    }

    private String guessExt(String contentType, String originalFilename) {
        if (originalFilename != null) {
            String name = originalFilename.toLowerCase();
            if (name.endsWith(".png")) return ".png";
            if (name.endsWith(".jpg")) return ".jpg";
            if (name.endsWith(".jpeg")) return ".jpeg";
            if (name.endsWith(".gif")) return ".gif";
            if (name.endsWith(".webp")) return ".webp";
        }
        return switch (contentType.toLowerCase()) {
            case "image/png" -> ".png";
            case "image/jpeg", "image/jpg" -> ".jpg";
            case "image/gif" -> ".gif";
            case "image/webp" -> ".webp";
            default -> "";
        };
    }
}
