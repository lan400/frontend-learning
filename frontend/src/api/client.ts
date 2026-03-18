import axios, { type AxiosRequestConfig, type InternalAxiosRequestConfig } from 'axios';
import type { ApiEnvelope } from '@/types/site';

const http = axios.create({
  baseURL: '/api',
  timeout: 20000,
});

http.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  const token = localStorage.getItem('xiaoshen-token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

http.interceptors.response.use(
  (response) => response.data,
  (error) => {
    const status = error.response?.status;
    let message = '请求失败，请稍后再试';

    if (status === 413) {
      message = '上传文件过大，图片不能超过 10MB，视频不能超过 50MB';
    } else if (typeof error.response?.data === 'string' && error.response.data.trim()) {
      message = error.response.data;
    } else {
      message = error.response?.data?.message || error.message || message;
    }

    return Promise.reject(new Error(message));
  },
);

function get<T>(url: string, config?: AxiosRequestConfig) {
  return http.get<ApiEnvelope<T>, ApiEnvelope<T>>(url, config);
}

function post<T, B = unknown>(url: string, data?: B, config?: AxiosRequestConfig<B>) {
  return http.post<ApiEnvelope<T>, ApiEnvelope<T>, B>(url, data, config);
}

function put<T, B = unknown>(url: string, data?: B, config?: AxiosRequestConfig<B>) {
  return http.put<ApiEnvelope<T>, ApiEnvelope<T>, B>(url, data, config);
}

function del<T>(url: string, config?: AxiosRequestConfig) {
  return http.delete<ApiEnvelope<T>, ApiEnvelope<T>>(url, config);
}

export default {
  get,
  post,
  put,
  delete: del,
};
