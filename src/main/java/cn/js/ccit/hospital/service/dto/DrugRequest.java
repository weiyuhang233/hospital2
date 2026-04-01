package cn.js.ccit.hospital.service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DrugRequest {
    @NotBlank(message = "药品名称不能为空")
    @Size(max = 100, message = "药品名称不能超过100")
    private String name;

    @Size(max = 100, message = "规格不能超过100")
    private String spec;

    @Size(max = 20, message = "单位不能超过20")
    private String unit;

    private BigDecimal price;

    private Boolean enabled;

    @Min(value = 0, message = "库存不能为负数")
    private Integer stock;
}
