import axios, { AxiosRequestConfig } from 'axios';

export const userID = '0000000000000299'; // 用户ID（智能体对话 user 标识）

// 带自定义请求头的 axios 封装（Authorization 等由调用方传入）
export const axiosWithHeaders = (config: AxiosRequestConfig) => {
  return axios({
    ...config,
    headers: {
      ...config.headers,
    }
  });
};
