<template>
  <div class="index-body">
    <div class="index-container">
      <!-- 顶部欢迎栏 -->
      <div class="welcome-header">
        <div class="welcome-text">
          <h2>{{ welcomeMsg }}</h2>
          <p>{{ currentTime }}</p>
        </div>
        <div class="user-avatar">{{ userName.charAt(0).toUpperCase() }}</div>
      </div>

      <!-- 统计卡片 -->
      <div class="stats-card-wrap">
        <div class="stats-card">
          <div class="icon icon-blue">
            <i class="el-icon-user"></i>
          </div>
          <div class="num">89</div>
          <div class="desc">今日访问人数</div>
        </div>
        <div class="stats-card">
          <div class="icon icon-green">
            <i class="el-icon-s-data"></i>
          </div>
          <div class="num">1.2万</div>
          <div class="desc">本月业务总量</div>
        </div>
        <div class="stats-card">
          <div class="icon icon-orange">
            <i class="el-icon-shopping-cart-2"></i>
          </div>
          <div class="num">368</div>
          <div class="desc">待处理订单</div>
        </div>
        <div class="stats-card">
          <div class="icon icon-purple">
            <i class="el-icon-s-tools"></i>
          </div>
          <div class="num">12</div>
          <div class="desc">系统待办事项</div>
        </div>
      </div>

      <!-- 快捷操作 -->
      <div class="quick-op-wrap">
        <h3>快捷操作</h3>
        <div class="quick-op-list">
          <div class="quick-op-item" @click="handleOp('user')">
            <i class="el-icon-user-solid"></i>
            <span>用户管理</span>
          </div>
          <div class="quick-op-item" @click="handleOp('order')">
            <i class="el-icon-order"></i>
            <span>订单管理</span>
          </div>
          <div class="quick-op-item" @click="handleOp('data')">
            <i class="el-icon-data-analysis"></i>
            <span>数据统计</span>
          </div>
          <div class="quick-op-item" @click="handleOp('setting')">
            <i class="el-icon-setting"></i>
            <span>系统设置</span>
          </div>
          <div class="quick-op-item" @click="handleOp('message')">
            <i class="el-icon-message"></i>
            <span>消息中心</span>
          </div>
          <div class="quick-op-item" @click="handleOp('help')">
            <i class="el-icon-question"></i>
            <span>帮助中心</span>
          </div>
        </div>
      </div>

      <!-- 返回按钮 -->
      <button class="back-btn" @click="goBack">返回登录页</button>
    </div>
  </div>
</template>

<script setup>
import { useIndexLogic } from '../assets/js/index.js';
import '../assets/css/index.css';
import { ref, onMounted, computed } from 'vue';
import { ElMessage } from 'element-plus';

const { goBack } = useIndexLogic();
const userName = ref('admin'); // 用户名

// 动态问候语
const welcomeMsg = computed(() => {
  const hour = new Date().getHours();
  if (hour < 6) return '凌晨好！欢迎回来';
  if (hour < 9) return '早上好！欢迎回来';
  if (hour < 12) return '上午好！欢迎回来';
  if (hour < 14) return '中午好！欢迎回来';
  if (hour < 18) return '下午好！欢迎回来';
  if (hour < 22) return '晚上好！欢迎回来';
  return '夜深了！注意休息';
});

// 当前时间
const currentTime = computed(() => {
  const date = new Date();
  return date.toLocaleDateString() + ' ' + date.toLocaleTimeString();
});

// 快捷操作点击事件
const handleOp = (type) => {
  const opMap = {
    user: '用户管理功能开发中...',
    order: '订单管理功能开发中...',
    data: '数据统计功能开发中...',
    setting: '系统设置功能开发中...',
    message: '消息中心功能开发中...',
    help: '帮助中心功能开发中...'
  };
  ElMessage.info(opMap[type]);
};

// 实时更新时间
onMounted(() => {
  setInterval(() => {
    currentTime.value = new Date().toLocaleDateString() + ' ' + new Date().toLocaleTimeString();
  }, 1000);
});
</script>

<style scoped></style>