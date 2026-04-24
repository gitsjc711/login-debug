<template>
  <div class="login-container">
    <h2>系统登录</h2>
    
    <div class="form-item">
      <label>账号</label>
      <input 
        type="text" 
        v-model="username" 
        placeholder="请输入登录账号（默认：admin）"
      />
    </div>
    
    <div class="form-item">
      <label>密码</label>
      <input 
        type="password" 
        v-model="password" 
        placeholder="请输入登录密码（默认：123456）"
      />
    </div>

    <!-- 验证码区域（错3次显示） -->
    <div class="form-item" v-if="errorCount >= 3">
      <label>验证码</label>
      <div class="captcha-wrap">
        <input 
          type="text" 
          v-model="captcha" 
          placeholder="请输入4位数字验证码"
        />
        <img 
          :src="captchaUrl" 
          alt="验证码"
          class="captcha-img"
          @click="refreshCaptcha"
          v-if="username"
        />
      </div>
    </div>

    <button class="login-btn" @click="handleLogin">登 录</button>
    <p v-if="errorCount>0" class="error-tip">错误次数：{{ errorCount }}（≥3次需输入验证码）</p>
    
    <div class="login-footer">
      © 2026 系统管理平台 - 版权所有
    </div>
  </div>
</template>

<script setup>
import { useLoginLogic } from '../assets/js/login.js';
import '../assets/css/login.css';

const {
  username,
  password,
  captcha,
  errorCount,
  captchaUrl,
  refreshCaptcha,
  handleLogin
} = useLoginLogic();
</script>

<style scoped></style>