package com.smartshop.service;

import com.smartshop.entity.Category;
import com.smartshop.mapper.CategoryMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.time.Duration;
import java.util.List;

/**
 * 分类 Service — 阶段五：Redis 分布式缓存
 * 优先查 Redis → 没命中则查 MySQL 并回写 → 增删改时清空缓存
 * Redis 不可用时自动降级为纯 MySQL，不影响业务
 */
@Service
public class CategoryService {

    private static final Logger log = LoggerFactory.getLogger(CategoryService.class);
    private static final String CACHE_KEY = "category:all";
    private static final long CACHE_TTL = 30;

    @Resource
    private CategoryMapper categoryMapper;

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    @SuppressWarnings("unchecked")
    public List<Category> findAll() {
        // 1. Redis 可用 → 先查缓存
        if (redisTemplate != null) {
            try {
                Object cached = redisTemplate.opsForValue().get(CACHE_KEY);
                if (cached != null) {
                    log.info("===== 命中Redis缓存：分类列表，不执行SQL =====");
                    return (List<Category>) cached;
                }
            } catch (Exception e) {
                log.warn("===== Redis异常，降级为MySQL查询分类 =====");
            }
        }

        // 2. 查 MySQL
        log.info("===== 缓存未命中，查询MySQL =====");
        List<Category> list = categoryMapper.findAll();

        // 3. Redis 可用 → 回写缓存
        if (redisTemplate != null) {
            try {
                redisTemplate.opsForValue().set(CACHE_KEY, list, Duration.ofMinutes(CACHE_TTL));
            } catch (Exception e) {
                log.warn("===== Redis异常，跳过缓存回写 =====");
            }
        }
        return list;
    }

    public Category findById(Integer id) {
        return categoryMapper.findById(id);
    }

    public int insert(Category category) {
        int rows = categoryMapper.insert(category);
        clearCache();
        return rows;
    }

    public int update(Category category) {
        int rows = categoryMapper.update(category);
        clearCache();
        return rows;
    }

    public int deleteById(Integer id) {
        int rows = categoryMapper.deleteById(id);
        clearCache();
        return rows;
    }

    private void clearCache() {
        if (redisTemplate != null) {
            try {
                log.info("===== 清空Redis分类缓存 =====");
                redisTemplate.delete(CACHE_KEY);
            } catch (Exception e) {
                log.warn("===== Redis异常，跳过清空缓存 =====");
            }
        }
    }
}
