package com.smartshop.entity;

import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 商品详情表 product
 */
@Data
public class Product implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer id;
    private String name;
    private String photoUrl;
    private Double price;
    private String descp;
    private Date releaseDate;
    private Integer catId;

    /** 非数据库字段，多表联查时填充 */
    private String catName;
}
