package cn.js.ccit.hospital.common.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
public class AesEncryptor {

    private static final String ALGORITHM = "AES/ECB/PKCS5Padding";
    private SecretKeySpec secretKey;

    public AesEncryptor(@Value("${app.encryption.secret}") String secret) {
        try {
            String normalized = normalizeSecret(secret);
            byte[] key = normalized.getBytes(StandardCharsets.UTF_8);
            int len = key.length;
            if (len != 16 && len != 24 && len != 32) {
                throw new IllegalArgumentException("Invalid AES key length: " + len + " bytes (must be 16/24/32). Please check app.encryption.secret");
            }
            this.secretKey = new SecretKeySpec(key, "AES");
        } catch (Exception e) {
            throw new RuntimeException("Error initializing AES encryptor", e);
        }
    }

    private String normalizeSecret(String secret) {
        if (secret == null) {
            return "";
        }
        String s = secret.trim();
        if ((s.startsWith("\"") && s.endsWith("\"")) || (s.startsWith("'") && s.endsWith("'"))) {
            s = s.substring(1, s.length() - 1).trim();
        }
        return s;
    }

    public String encrypt(String strToEncrypt) {
        if (strToEncrypt == null) {
            return null;
        }
        try {
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            return Base64.getEncoder().encodeToString(cipher.doFinal(strToEncrypt.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new RuntimeException("Error encrypting string", e);
        }
    }

    public String decrypt(String strToDecrypt) {
        if (strToDecrypt == null) {
            return null;
        }
        try {
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            return new String(cipher.doFinal(Base64.getDecoder().decode(strToDecrypt)));
        } catch (Exception e) {
            // 如果解密失败（例如，数据本身就不是密文），则直接返回原文
            return strToDecrypt;
        }
    }
}
