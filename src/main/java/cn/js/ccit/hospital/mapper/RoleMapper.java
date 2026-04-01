package cn.js.ccit.hospital.mapper;

import cn.js.ccit.hospital.domain.entity.Role;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface RoleMapper extends BaseMapper<Role> {

    @Select("SELECT * FROM t_role WHERE code = #{code} LIMIT 1")
    Role findByCode(String code);
}
