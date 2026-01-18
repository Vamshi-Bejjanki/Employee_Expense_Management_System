import api from './api';

class AuthService {
  async login(employeeId, password) {
    const response = await api.post('/auth/login', {
      employeeId,
      password,
    });
    return response.data; // { token, user }
  }

  async signup(userData) {
    const response = await api.post('/auth/signup', userData);
    return response.data; // { message, user }
  }

  async getCurrentUser() {
    const response = await api.get('/auth/me');
    return response.data;
  }

  logout() {
    localStorage.clear();
    window.location.href = '/login';
  }
}

export default new AuthService();
