package cn.js.ccit.hospital.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_medical_record")
public class MedicalRecord extends BaseEntity {
    private Long appointmentId;
    private Long doctorId;
    private Long userId;
    private String diagnosis;
    private String advice;
    private String attachments;
}
