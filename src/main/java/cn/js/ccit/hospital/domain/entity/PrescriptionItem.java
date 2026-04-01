package cn.js.ccit.hospital.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_prescription_item")
public class PrescriptionItem extends BaseEntity {
    private Long recordId;
    private Long drugId;
    private String drugNameSnapshot;
    private Integer quantity;
    private String usageText;
    private String remark;
}
