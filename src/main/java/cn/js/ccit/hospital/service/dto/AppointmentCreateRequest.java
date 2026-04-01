package cn.js.ccit.hospital.service.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AppointmentCreateRequest {
    @NotNull(message = "排班ID不能为空")
    private Long scheduleId;
    private String remark;
}
