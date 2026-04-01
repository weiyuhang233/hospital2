package cn.js.ccit.hospital.domain.entity;

import cn.js.ccit.hospital.domain.enums.ScheduleStatus;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_schedule")
public class Schedule extends BaseEntity {
    private Long doctorId;
    private Long deptId;
    private LocalDate scheduleDate;
    private String period; // MORNING/AFTERNOON/EVENING
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer totalSlots;
    private Integer remainingSlots;
    private Integer version;
    private ScheduleStatus status;
    private LocalDateTime signDeadline;
    private BigDecimal registrationFee;
}
