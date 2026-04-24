package org.liao.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class RedisUtil {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 存储验证码
     */
    public void setCaptcha(String sessionId, String captcha) {
        String key = "captcha:" + sessionId;
        redisTemplate.opsForValue().set(key, captcha, 1, TimeUnit.MINUTES);
    }

    /**
     * 获取验证码
     */
    public String getCaptcha(String sessionId) {
        String key = "captcha:" + sessionId;
        Object value = redisTemplate.opsForValue().get(key);
        return value != null ? value.toString() : null;
    }

    /**
     * 删除验证码
     */
    public void deleteCaptcha(String sessionId) {
        String key = "captcha:" + sessionId;
        redisTemplate.delete(key);
    }

    /**
     * 检查验证码是否存在
     */
    public boolean hasCaptcha(String sessionId) {
        String key = "captcha:" + sessionId;
        return redisTemplate.hasKey(key);
    }

    /**
     * 获取验证码剩余时间
     */
    public Long getCaptchaTtl(String sessionId) {
        String key = "captcha:" + sessionId;
        return redisTemplate.getExpire(key, TimeUnit.SECONDS);
    }
}