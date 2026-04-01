package cn.js.ccit.hospital.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    /**
     * JWT 密钥
     */
    private String secret;
    /**
     * 过期时间（毫秒）
     */
    private long expiration;
    /**
     * 签发方
     */
    private String issuer;
}
