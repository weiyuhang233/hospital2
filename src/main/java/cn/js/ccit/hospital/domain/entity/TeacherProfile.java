package cn.js.ccit.hospital.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_teacher_profile")
public class TeacherProfile extends BaseEntity {
    private Long userId;
    private String teacherNo;
    private String title;
    private String department;
}
