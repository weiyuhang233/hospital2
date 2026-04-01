package cn.js.ccit.hospital.service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DrugRestockRequest {

    @NotNull(message = "补货数量不能为空")
    @Min(value = 1, message = "补货数量至少为1")
    private Integer qty;
}
