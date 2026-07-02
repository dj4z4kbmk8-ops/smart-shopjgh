package com.smartshop.mapper;

import com.smartshop.entity.Role;
import com.smartshop.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 用户 Mapper — 为 Spring Security 提供认证数据
 */
@Mapper
public interface UserMapper {

    /**
     * 根据用户名查询用户
     */
    @Select("SELECT * FROM t_user WHERE username = #{username}")
    User findByUsername(String username);

    /**
     * 根据用户ID查询其所有角色
     */
    @Select("SELECT r.id, r.role FROM t_role r " +
            "INNER JOIN t_user_role ur ON r.id = ur.role_id " +
            "WHERE ur.user_id = #{userId}")
    List<Role> findRolesByUserId(Integer userId);
}
