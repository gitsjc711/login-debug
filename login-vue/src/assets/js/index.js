import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';

// 封装首页逻辑
export function useIndexLogic() {
  const router = useRouter();

  // 返回登录页（加友好提示）
  const goBack = () => {
    // ElMessage.info('返回登录页'); // 信息弹窗
    router.push('/');
  };

  return {
    goBack
  };
}