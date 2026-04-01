package cn.js.ccit.hospital.mapper;

import cn.js.ccit.hospital.domain.entity.Role;
import cn.js.ccit.hospital.domain.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("SELECT * FROM t_user WHERE username = #{username} LIMIT 1")
    User findByUsername(String username);

    @Select("""
            SELECT r.* FROM t_role r 
            INNER JOIN t_user_role ur ON r.id = ur.role_id 
            WHERE ur.user_id = #{userId}
            """)
    List<Role> findRolesByUserId(Long userId);

    @Select("""
            SELECT u.*
            FROM t_user u
            JOIN t_user_role ur ON u.id = ur.user_id
            JOIN t_role r ON r.id = ur.role_id
            WHERE r.code = 'STUDENT'
            """)
    List<User> listStudents();
}
