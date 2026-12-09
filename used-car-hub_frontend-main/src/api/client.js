import axios from 'axios';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8081/api',
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('usedcar-token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (res) => res,
  (err) => {
    if (err.response?.status === 401) {
      localStorage.removeItem('usedcar-token');
      localStorage.removeItem('usedcar-user');
      if (!window.location.pathname.startsWith('/login')) {
        window.location.href = '/login';
      }
    }
    return Promise.reject(err);
  }
);

export const IMAGE_BASE = import.meta.env.VITE_IMAGE_BASE || 'http://localhost:8081/uploads/';

export const uploadUrl = (url) => {
  if (!url) return null;
  if (url.startsWith('http://') || url.startsWith('https://')) return url;
  return IMAGE_BASE + url.replace(/^\/uploads\//, '');
};

export const carImageUrl = (car) =>
  car && car.imageUrl ? uploadUrl(car.imageUrl) : null;

export default api;