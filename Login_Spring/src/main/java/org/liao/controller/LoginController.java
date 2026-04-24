package org.liao.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.liao.pojo.LoginRequest;
import org.liao.utils.CaptchaUtil;
import org.liao.utils.RedisUtil;
import org.liao.utils.IpUtil;
import org.liao.utils.RateLimiterUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 登录核心控制器
 */
@RestController
@CrossOrigin
public class LoginController {
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private RateLimiterUtil rateLimiterUtil;
    private static final Map<String, Integer> sessionErrorMap = new HashMap<>();

    // 测试账号密码（固定）
    private static final String CORRECT_USER = "admin";
    private static final String CORRECT_PWD = "123456";

    // 验证码错误次数阈值
    private static final int CAPTCHA_THRESHOLD = 3;
    private static final int MAX_IP_FAIL_COUNT = 10;

    private static final String CUSTOM_SESSION_COOKIE = "MY_SESSION_ID";
    private void log(String sessionId, String message) {
        System.out.println("[SESSION: " + sessionId + "] " + message);
    }

    @GetMapping("/login/captcha")
    public void captcha(HttpServletRequest request,
                        HttpServletResponse response) throws IOException {
        String sessionId = null;
        Cookie[] cookies = request.getCookies();

        // 1. 先尝试获取现有的 SESSION ID
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (CUSTOM_SESSION_COOKIE.equals(cookie.getName())) {
                    sessionId = cookie.getValue();
                    break;
                }
            }
        }

        // 2. 如果没有，再创建新的
        if (sessionId == null) {
            sessionId = UUID.randomUUID().toString();
            Cookie sessionCookie = new Cookie(CUSTOM_SESSION_COOKIE, sessionId);
            sessionCookie.setMaxAge(30 * 60);
            sessionCookie.setPath("/");
            response.addCookie(sessionCookie);
        }
        // 生成验证码
        String code = CaptchaUtil.generateCaptchaCode();
        redisUtil.setCaptcha(sessionId, code);
        Long ttl = redisUtil.getCaptchaTtl(sessionId);
        log(sessionId, "生成验证码: " + code + "，剩余时间: " + ttl + "秒");
        // 返回验证码图片
        response.setContentType("image/png");
        response.getOutputStream().write(CaptchaUtil.generateCaptchaImage(code));
    }

    // 登录校验

    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody LoginRequest req,HttpServletRequest request,HttpServletResponse response) {
        Map<String, Object> res = new HashMap<>();
        String username = req.getUsername();
        String password = req.getPassword();
        String inputCaptcha = req.getCaptcha(); // 用户输入的验证码
        String clientIp = IpUtil.getIpAddress(request);

        if (rateLimiterUtil.isIpLocked(clientIp)) {
            res.put("success", false);
            res.put("message", "IP已被锁定，请30分钟后再试");
            res.put("errorCount", MAX_IP_FAIL_COUNT);
            return res;
        }
        String sessionId = null;
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (CUSTOM_SESSION_COOKIE.equals(cookie.getName())) {
                    sessionId = cookie.getValue();
                    break;
                }
            }
        }
        if (sessionId == null) {
            sessionId = UUID.randomUUID().toString();
            Cookie sessionCookie = new Cookie(CUSTOM_SESSION_COOKIE, sessionId);
            sessionCookie.setMaxAge(30 * 60);
            sessionCookie.setPath("/");
            response.addCookie(sessionCookie);
        }
        // 1. 获取当前错误次数
        int errCount = sessionErrorMap.getOrDefault(sessionId, 0);
        res.put("errorCount", errCount);
        res.put("success", false);
        log(sessionId, "登录开始，用户: " + username + ", 当前错误次数: " + errCount);
        // 2. 错误≥3次，强制校验验证码
        if (errCount >= CAPTCHA_THRESHOLD) {
            String storedCaptcha = redisUtil.getCaptcha(sessionId);
            log(sessionId, "需要验证码，存储的验证码: " + storedCaptcha + ", 输入的验证码: " + inputCaptcha);

            // 校验逻辑（覆盖所有异常情况）
            if (storedCaptcha == null) {
                res.put("message", "验证码已过期，请点击图片刷新");
                res.put("errorCount", errCount);
                return res;
            }
            if (inputCaptcha == null || inputCaptcha.trim().isEmpty()) {
                res.put("message", "请输入验证码");
                res.put("errorCount", errCount);
                return res;
            }
            if (!storedCaptcha.equals(inputCaptcha.trim())) { // 去空格，避免输入时多打空格
                res.put("message", "验证码错误");
                errCount++;
                sessionErrorMap.put(sessionId, errCount);
                res.put("errorCount", errCount);
                return res;
            }
            // 验证码正确后，移除（防止重复使用）
            redisUtil.deleteCaptcha(sessionId);
        }

        // 3. 校验账号密码
        if (CORRECT_USER.equals(username) && CORRECT_PWD.equals(password)) {
            // 登录成功：清空错误次数
            redisUtil.deleteCaptcha(sessionId);
            sessionErrorMap.remove(sessionId);
            rateLimiterUtil.resetFailCount(clientIp);
            res.put("success", true);
            res.put("message", "登录成功");
            res.put("errorCount", 0);
            return res;
        } else {
            // 登录失败：错误次数+1
            errCount++;
            sessionErrorMap.put(sessionId, errCount);
            res.put("errorCount", errCount);
            res.put("message", "账号或密码错误");
            int ipFailCount = rateLimiterUtil.incrementFailCount(clientIp);
            if (ipFailCount >= MAX_IP_FAIL_COUNT) {
                rateLimiterUtil.lockIp(clientIp);
                res.put("message", "IP尝试次数过多，已锁定30分钟");
                log(sessionId, "IP " + clientIp + " 已被锁定");
            }
            log(sessionId, "登录失败，新错误次数: " + errCount);
            return res;
        }
    }
    /**
     * 首页接口（登录成功后跳转）
     */
    @GetMapping("/index")
    public ResponseEntity<Map<String, Object>> index() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "欢迎进入首页");
        result.put("data", "这是简洁的首页内容");
        return ResponseEntity.ok(result);
    }

}