import api from './api';
import { removeToken, getToken } from '../utils/tokenHelper';

class AuthService {
  // ================= LOGIN =================
  async login(employeeId, password) {
    const response = await api.post('/api/auth/login', {
      employeeId,
      password,
    });

    // Backend returns: { token, user }
    return response.data;
  }

  // ================= SIGNUP =================
  async signup(userData) {
    const response = await api.post('/api/auth/signup', userData);
    return response.data;
  }

  // ================= CURRENT USER =================
  async getCurrentUser() {
    const response = await api.get('/api/auth/me');
    return response.data;
  }

  // ================= LOGOUT =================
  logout() {
    removeToken();
    window.location.href = '/login';
  }

  // ================= AUTH CHECK =================
  isAuthenticated() {
    return !!getToken();
  }
}

export default new AuthService();
