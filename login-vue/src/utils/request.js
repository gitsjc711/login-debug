import axios from 'axios';

const request = axios.create({
  baseURL: 'http://localhost:8080',  // 后端接口地址
  timeout: 5000,
  withCredentials: true
});

// 请求拦截器（可选，加个请求头防止跨域问题）
request.interceptors.request.use(
  config => {
    config.headers['Content-Type'] = 'application/json;charset=utf-8';
    return config;
  },
  error => {
    return Promise.reject(error);
  }
);

// 响应拦截器
request.interceptors.response.use(
  response => {
    // 只要HTTP状态码是2xx，都算成功，直接返回数据
    return response.data;
  },
  error => {
    // 只在真正的请求失败时弹框（比如404、500、网络断开）
    const errMsg = error.message || '请求失败';
    // 排除“取消请求”这类非错误场景
    if (!axios.isCancel(error)) {
      alert(`请求异常：${errMsg}`);
    }
    return Promise.reject(error);
  }
);

export default request;