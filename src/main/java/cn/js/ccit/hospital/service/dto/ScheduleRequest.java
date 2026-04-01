package cn.js.ccit.hospital.service.dto;

import cn.js.ccit.hospital.domain.enums.ScheduleStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class ScheduleRequest {
    @NotNull(message = "医生ID不能为空")
    private Long doctorId;
    @NotNull(message = "科室ID不能为空")
    private Long deptId;
    @NotNull(message = "排班日期不能为空")
    private LocalDate scheduleDate;
    @NotBlank(message = "班次不能为空")
    private String period;
    private LocalTime startTime;
    private LocalTime endTime;
    @NotNull(message = "号源总数不能为空")
    @Min(value = 1, message = "号源总数必须大于0")
    private Integer totalSlots;
    private LocalDateTime signDeadline;
    private ScheduleStatus status;
}
