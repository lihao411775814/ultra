import axios from 'axios';

const request = axios.create({
  // 你的后端地址
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080',
  timeout: 10000,
});

request.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) config.headers['Authorization'] = 'Bearer ' + token;
  return config;
});

request.interceptors.response.use(
  (res) => {
    if (res.data.code === 200) return res.data;
    if (res.data.code === 401) {
      localStorage.removeItem('token');
      // TanStack Router 的跳转方式比较特殊，这里先用原生跳转兜底
      window.location.href = '/sign-in';
    }
    return Promise.reject(new Error(res.data.msg));
  },
  (err) => Promise.reject(err)
);

export default request;