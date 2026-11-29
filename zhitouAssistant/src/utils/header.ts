import axios, { AxiosRequestConfig } from 'axios';

export const userID = '0000000000000299'; // 用户ID（智能体对话 user 标识）

const API_BASE = String(process.env.VUE_APP_APIHOST || '/api').replace(/\/+$/, '')

// 原生 axios 不读取 request.ts 的 baseURL。个人版部署在 /api/ 下时，
// /v1/files/upload 必须补成 /api/v1/files/upload，否则会落到根路径 404。
const withApiBase = (url?: string) => {
  if (!url) return url
  if (/^https?:\/\//i.test(url)) return url
  if (url === API_BASE || url.startsWith(`${API_BASE}/`)) return url
  return `${API_BASE}/${url.replace(/^\/+/, '')}`
}

// 带自定义请求头的 axios 封装（Authorization 等由调用方传入）
export const axiosWithHeaders = (config: AxiosRequestConfig) => {
  return axios({
    ...config,
    url: withApiBase(config.url),
    headers: {
      ...config.headers,
    }
  });
};
