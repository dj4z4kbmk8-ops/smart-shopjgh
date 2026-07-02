package com.smartshop.entity;

import lombok.Data;

/**
 * 角色表 t_role
 */
@Data
public class Role {
    private Integer id;
    private String role;      // ROLE_admin / ROLE_normal
}
