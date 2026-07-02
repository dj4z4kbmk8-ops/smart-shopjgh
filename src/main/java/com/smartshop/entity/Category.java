package com.smartshop.entity;

import lombok.Data;
import java.io.Serializable;

/**
 * 商品分类表 category
 */
@Data
public class Category implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer id;
    private String name;
    private String descp;
}
