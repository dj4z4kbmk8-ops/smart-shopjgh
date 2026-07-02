package com.smartshop;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * 智慧商品信息管理系统 - 启动类
 * @EnableCaching 开启声明式缓存（阶段五）
 */
@SpringBootApplication
@MapperScan("com.smartshop.mapper")
@EnableCaching
public class SmartShopApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmartShopApplication.class, args);
    }
}
