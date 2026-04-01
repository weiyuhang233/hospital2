package cn.js.ccit.hospital.mapper;

import cn.js.ccit.hospital.domain.entity.PrescriptionItem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PrescriptionItemMapper extends BaseMapper<PrescriptionItem> {

    @Select("SELECT * FROM t_prescription_item WHERE record_id = #{recordId} ORDER BY id")
    List<PrescriptionItem> findByRecordId(Long recordId);
}
