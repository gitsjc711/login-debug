package org.liao.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class RateLimiterUtil {
    
    @Autowired
    private StringRedisTemplate redisTemplate;
    
    private static final long LOCK_DURATION = 30 * 60; // 锁定30分钟
    
    /**
     * 检查IP是否被锁定
     */
    public boolean isIpLocked(String ip) {
        String key = "login:lock:ip:" + ip;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
    
    /**
     * 锁定IP
     */
    public void lockIp(String ip) {
        String key = "login:lock:ip:" + ip;
        redisTemplate.opsForValue().set(key, "1", LOCK_DURATION, TimeUnit.SECONDS);
    }

    /**
     * 记录登录失败次数（基于IP）
     */
    public int incrementFailCount(String ip) {
        String key = "login:fail:ip:" + ip;
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count == 1) {
            redisTemplate.expire(key, 15, TimeUnit.MINUTES);
        }
        return count != null ? count.intValue() : 0;
    }

    
    /**
     * 获取失败次数
     */
    public int getFailCount(String ip) {
        String key = "login:fail:ip:" + ip;
        String count = redisTemplate.opsForValue().get(key);
        return count != null ? Integer.parseInt(count) : 0;
    }
    
    /**
     * 重置失败次数
     */
    public void resetFailCount(String ip) {
        String key = "login:fail:ip:" + ip;
        redisTemplate.delete(key);
    }

    
    /**
     * 检查IP请求频率（滑动窗口）
     */
    public boolean checkIpRateLimit(String ip, int maxRequests, int windowSeconds) {
        String key = "login:rate:ip:" + ip;
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count == 1) {
            redisTemplate.expire(key, windowSeconds, TimeUnit.SECONDS);
        }
        return count != null && count <= maxRequests;
    }
}
