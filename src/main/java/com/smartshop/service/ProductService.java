package com.smartshop.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.smartshop.entity.Product;
import com.smartshop.mapper.ProductMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);
    private static final String LIST_CACHE_PREFIX = "product:list:";
    private static final long LIST_CACHE_TTL = 10;

    @Resource
    private ProductMapper productMapper;

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 动态条件分页 — Redis优先 + PageHelper物理分页
     * PageInfo 继承 ArrayList，Jackson 无法正确序列化其元数据，
     * 因此用 Map 包装 list + total + pages，兼容 JSON 序列化。
     */
    @SuppressWarnings("unchecked")
    public PageInfo<Product> findByCondition(int pageNum, int pageSize,
                                              String name, Integer catId,
                                              Double minPrice, Double maxPrice) {
        String cacheKey = LIST_CACHE_PREFIX + pageNum + ":" + pageSize + ":" +
                (name == null ? "" : name) + ":" +
                (catId == null ? "" : catId) + ":" +
                (minPrice == null ? "" : minPrice) + ":" +
                (maxPrice == null ? "" : maxPrice);

        // 1. Redis 可用 → 先查缓存
        if (redisTemplate != null) {
            try {
                Object cached = redisTemplate.opsForValue().get(cacheKey);
                if (cached instanceof Map) {
                    Map<String, Object> cacheMap = (Map<String, Object>) cached;
                    List<Product> cachedList = (List<Product>) cacheMap.get("list");
                    long total = ((Number) cacheMap.get("total")).longValue();
                    int pages = ((Number) cacheMap.get("pages")).intValue();

                    log.info("===== 命中Redis缓存：商品列表，不执行SQL =====");
                    PageInfo<Product> pageInfo = new PageInfo<>(cachedList);
                    pageInfo.setTotal(total);
                    pageInfo.setPages(pages);
                    pageInfo.setPageNum(pageNum);
                    pageInfo.setPageSize(pageSize);
                    return pageInfo;
                }
            } catch (Exception e) {
                log.warn("===== Redis异常，降级为MySQL查询商品 =====");
            }
        }

        // 2. 查 MySQL（PageHelper 物理分页）
        log.info("===== 缓存未命中，查询MySQL =====");
        PageHelper.startPage(pageNum, pageSize);
        List<Product> list = productMapper.findByCondition(name, catId, minPrice, maxPrice);
        PageInfo<Product> pageInfo = new PageInfo<>(list);

        // 3. Redis 可用 → 回写缓存（Map 包装，避免 PageInfo JSON 序列化问题）
        if (redisTemplate != null) {
            try {
                Map<String, Object> cacheMap = new HashMap<>();
                cacheMap.put("list", pageInfo.getList());
                cacheMap.put("total", pageInfo.getTotal());
                cacheMap.put("pages", pageInfo.getPages());
                redisTemplate.opsForValue().set(cacheKey, cacheMap, Duration.ofMinutes(LIST_CACHE_TTL));
            } catch (Exception e) {
                log.warn("===== Redis异常，跳过缓存回写 =====");
            }
        }
        return pageInfo;
    }

    /** 根据ID查商品 — 声明式缓存（@Cacheable） */
    @Cacheable(value = "product", key = "#id")
    public Product findById(Integer id) {
        log.info("===== @Cacheable未命中，查询MySQL: product id={} =====", id);
        return productMapper.findByIdWithCategory(id);
    }

    public int insert(Product product) {
        int rows = productMapper.insert(product);
        clearListCache();
        return rows;
    }

    /** 更新 — 同步声明式缓存 + 清空列表Redis */
    @CachePut(value = "product", key = "#product.id")
    public Product update(Product product) {
        productMapper.update(product);
        clearListCache();
        return productMapper.findByIdWithCategory(product.getId());
    }

    /** 删除 — 清除声明式缓存 + 清空列表Redis */
    @CacheEvict(value = "product", key = "#id")
    public int deleteById(Integer id) {
        clearListCache();
        return productMapper.deleteById(id);
    }

    private void clearListCache() {
        if (redisTemplate != null) {
            try {
                log.info("===== 清空Redis商品列表缓存 =====");
                redisTemplate.delete(redisTemplate.keys("product:list:*"));
            } catch (Exception e) {
                log.warn("===== Redis异常，跳过清空缓存 =====");
            }
        }
    }
}
