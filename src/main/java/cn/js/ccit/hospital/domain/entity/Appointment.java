package cn.js.ccit.hospital.domain.entity;

import cn.js.ccit.hospital.domain.enums.AppointmentStatus;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_appointment")
public class Appointment extends BaseEntity {
    private Long userId;
    private Long doctorId;
    private Long deptId;
    private Long scheduleId;
    private AppointmentStatus status;
    private Integer queueNum;  // 排队号
    private String remark;
    private LocalDateTime signTime;
    private LocalDateTime finishTime;
    private LocalDateTime cancelTime;
    private LocalDateTime expireTime;
}
