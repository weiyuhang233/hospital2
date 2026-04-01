package cn.js.ccit.hospital.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_doctor")
public class Doctor extends BaseEntity {
    private Long userId;
    private Long deptId;
    private String doctorJobNo;
    private String name;
    private String title;
    private String intro;
    private Boolean enabled;
}
