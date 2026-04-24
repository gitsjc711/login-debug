import { ref, computed } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus'; // 引入Element弹窗
import request from '../../utils/request.js';

// 封装登录页的逻辑（组合式函数）
export function useLoginLogic() {
  const router = useRouter();

  // 响应式数据
  const username = ref('');
  const password = ref('');
  const captcha = ref('');
  const errorCount = ref(0);
  const refreshKey = ref(Date.now());


  // 验证码URL（正确拼接）
  const captchaUrl = computed(() => {
    if (!username.value) return '';
    return `http://localhost:8080/login/captcha?username=${username.value}&t=${refreshKey.value}`;
  });

  // 刷新验证码
  const refreshCaptcha = () => {
    captcha.value = '';
    refreshKey.value = Date.now();
  };
  

  const handleLogin = async () => {
    // 基础校验
    if (!username.value || !password.value) {
      ElMessage.warning('账号和密码不能为空！'); // 警告弹窗
      return;
    }
    if (errorCount.value >= 3 && !captcha.value) {
      ElMessage.warning('请输入验证码！');
      return;
    }

    try {
      const res = await request.post('/login', {
        username: username.value,
        password: password.value,
        captcha: captcha.value
      });

      if (res.success) {
        ElMessage.success('登录成功！'); // 成功弹窗
        errorCount.value = 0;
        captcha.value = '';
        router.push('/index');
        return;
      }

      // 失败提示
      errorCount.value = res.errorCount;
      ElMessage.error(res.message); // 错误弹窗
      if (errorCount.value >= 3) {
        refreshCaptcha();
      }

    } catch (err) {
      errorCount.value++;
      ElMessage.error('网络异常，请稍后重试！');
      console.error('登录请求异常：', err);
    }
  };

  // 暴露需要的变量/方法
  return {
    username,
    password,
    captcha,
    errorCount,
    captchaUrl,
    refreshCaptcha,
    handleLogin
  };
}