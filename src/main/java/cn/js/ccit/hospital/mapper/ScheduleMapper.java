package cn.js.ccit.hospital.mapper;

import cn.js.ccit.hospital.domain.entity.Schedule;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ScheduleMapper extends BaseMapper<Schedule> {

    /**
     * 乐观锁扣减号源
     */
    @Update("""
            UPDATE t_schedule
            SET remaining_slots = remaining_slots - 1, version = version + 1, updated_at = NOW()
            WHERE id = #{id} AND remaining_slots > 0 AND version = #{version}
            """)
    int tryDeductSlot(@Param("id") Long id, @Param("version") Integer version);

    /**
     * 号源回流
     */
    @Update("""
            UPDATE t_schedule
            SET remaining_slots = remaining_slots + 1, version = version + 1, updated_at = NOW()
            WHERE id = #{id}
            """)
    int returnSlot(@Param("id") Long id);
}
