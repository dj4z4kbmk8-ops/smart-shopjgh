package com.smartshop.entity;

import lombok.Data;

/**
 * 用户表 t_user
 */
@Data
public class User {
    private Integer id;
    private String username;
    private String password;
    private Integer active;   // 1=可用, 0=不可用
}
