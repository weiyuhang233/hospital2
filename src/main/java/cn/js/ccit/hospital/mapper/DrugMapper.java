package cn.js.ccit.hospital.mapper;

import cn.js.ccit.hospital.domain.entity.Drug;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface DrugMapper extends BaseMapper<Drug> {

    @Update("""
            UPDATE t_drug
            SET stock = stock - #{qty}, updated_at = NOW()
            WHERE id = #{id} AND stock >= #{qty}
            """)
    int tryDeductStock(@Param("id") Long id, @Param("qty") Integer qty);

    @Update("""
            UPDATE t_drug
            SET stock = stock + #{qty}, updated_at = NOW()
            WHERE id = #{id}
            """)
    int returnStock(@Param("id") Long id, @Param("qty") Integer qty);
}

