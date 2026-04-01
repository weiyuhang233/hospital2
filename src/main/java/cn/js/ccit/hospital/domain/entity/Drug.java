package cn.js.ccit.hospital.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_drug")
public class Drug extends BaseEntity {
    private String name;
    private String spec;
    private String unit;
    private BigDecimal price;
    private Boolean enabled;
    private Integer stock;
}
