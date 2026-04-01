package cn.js.ccit.hospital.service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PrescriptionItemRequest {
    @NotNull(message = "药品ID不能为空")
    private Long drugId;

    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量至少为1")
    private Integer quantity;

    @Size(max = 255, message = "用法不能超过255")
    private String usageText;

    @Size(max = 255, message = "备注不能超过255")
    private String remark;
}
