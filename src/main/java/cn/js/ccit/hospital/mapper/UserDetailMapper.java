package cn.js.ccit.hospital.mapper;

import cn.js.ccit.hospital.domain.entity.UserDetail;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserDetailMapper extends BaseMapper<UserDetail> {
    @Select("SELECT * FROM t_user_detail WHERE user_id = #{userId} LIMIT 1")
    UserDetail findByUserId(Long userId);
}