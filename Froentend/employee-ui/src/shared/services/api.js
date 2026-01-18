import axios from 'axios';
import { getToken, removeToken } from '../utils/tokenHelper';

const api = axios.create({
  baseURL: 'http://localhost:8080/api', // ✅ FIXED
  headers: {
    'Content-Type': 'application/json',
  },
});

// Attach JWT
api.interceptors.request.use(
  (config) => {
    const token = getToken();
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Handle auth errors
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 || error.response?.status === 403) {
      removeToken();
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default api;
