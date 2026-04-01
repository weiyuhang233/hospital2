package cn.js.ccit.hospital.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_student_profile")
public class StudentProfile extends BaseEntity {
    private Long userId;
    private String studentNo;
    private String grade;
    private String major;
    private String className;
}
