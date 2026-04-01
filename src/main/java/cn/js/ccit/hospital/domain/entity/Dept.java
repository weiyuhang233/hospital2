package cn.js.ccit.hospital.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_dept")
public class Dept extends BaseEntity {
    private String name;
    private String description;
    private Boolean enabled;
    private Integer sort;
}
