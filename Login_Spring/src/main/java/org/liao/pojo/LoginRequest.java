package org.liao.pojo;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录请求参数
 */
@Data
public class LoginRequest {
    // 账号（不能为空）
    @NotBlank(message = "账号不能为空")
    private String username;
    // 密码（不能为空）
    @NotBlank(message = "密码不能为空")
    private String password;
    // 验证码（可选，错误超3次时必填）
    private String captcha;
}
