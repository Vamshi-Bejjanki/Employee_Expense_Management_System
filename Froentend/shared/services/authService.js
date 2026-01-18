import api from './api';
import { setToken, removeToken, getToken } from '../utils/tokenHelper';

class AuthService {
  // Login
  async login(employeeId, password) {
    try {
      const response = await api.post('/auth/login', {
        employeeId,
        password,
      });

      if (response.data.token) {
        setToken(response.data.token);
        return {
          success: true,
          user: response.data.user,
          token: response.data.token,
        };
      }

      return {
        success: false,
        message: 'Login failed',
      };
    } catch (error) {
      return {
        success: false,
        message: error.response?.data?.message || 'Login failed. Please try again.',
      };
    }
  }

  // Signup
  async signup(userData) {
    try {
      const response = await api.post('/auth/signup', userData);

      return {
        success: true,
        message: response.data.message || 'Signup successful! Please login.',
      };
    } catch (error) {
      return {
        success: false,
        message: error.response?.data?.message || 'Signup failed. Please try again.',
      };
    }
  }

  // Get Current User
  async getCurrentUser() {
    try {
      const response = await api.get('/auth/me');
      return {
        success: true,
        user: response.data,
      };
    } catch (error) {
      return {
        success: false,
        message: 'Failed to fetch user data',
      };
    }
  }

  // Logout
  logout() {
    removeToken();
    window.location.href = '/login';
  }

  // Check if user is authenticated
  isAuthenticated() {
    return !!getToken();
  }
}

export default new AuthService();