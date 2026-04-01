package cn.js.ccit.hospital.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "aliyun.oss")
public class OssProperties {
    private String endpoint;
    private String bucket;
    private String accessKeyId;
    private String accessKeySecret;
    /**
     * Public base url, e.g. https://bucket.oss-cn-xxx.aliyuncs.com
     */
    private String publicBaseUrl;
}
