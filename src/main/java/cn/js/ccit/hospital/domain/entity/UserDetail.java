package cn.js.ccit.hospital.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_user_detail")
public class UserDetail extends BaseEntity {
    private Long userId;
    private String avatarUrl;
    private Integer gender; // 0-未知 1-男 2-女
    private LocalDate birthday;
    private String bio;
}