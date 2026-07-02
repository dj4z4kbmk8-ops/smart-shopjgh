package com.smartshop.service;

import com.smartshop.entity.Role;
import com.smartshop.entity.User;
import com.smartshop.mapper.UserMapper;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 用户 Service — 为 Spring Security 的自定义 UserDetailsService 提供数据
 */
@Service
public class UserService {

    @Resource
    private UserMapper userMapper;

    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    public List<Role> findRolesByUserId(Integer userId) {
        return userMapper.findRolesByUserId(userId);
    }
}
