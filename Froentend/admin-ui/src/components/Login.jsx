import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { LogIn, FileText, AlertCircle, CheckCircle } from 'lucide-react';

import authService from '../shared/services/authService';
import { setUserData, setToken } from '../shared/utils/tokenHelper';
import Button from '../shared/components/Button';

const Login = () => {
  const navigate = useNavigate();

  const [isSignup, setIsSignup] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const [formData, setFormData] = useState({
    employeeId: '',
    password: '',
    fullName: '',
    upiId: '',
  });

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
  };

  // ================= LOGIN =================
  const handleLogin = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      const response = await authService.login(
        formData.employeeId,
        formData.password
      );

      if (!response.success) {
        setError(response.message || 'Login failed');
        return;
      }

      // Save JWT + user
      setToken(response.token);
      setUserData(response.user);

      // ✅ ADMIN role check (FIXED PATH)
      if (response.user.role === 'ADMIN') {
        navigate('/admin/dashboard');
      } else {
        setError(
          'This portal is for admins only. Please use the correct portal for your role.'
        );
      }
    } catch (err) {
      const message =
        err?.response?.data?.message ||
        'Invalid credentials or server error.';
      setError(message);
    } finally {
      setLoading(false);
    }
  };

  // ================= SIGNUP =================
  const handleSignup = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    setLoading(true);

    try {
      const response = await authService.signup({
        employeeId: formData.employeeId,
        fullName: formData.fullName,
        password: formData.password,
        upiId: formData.upiId,
      });

      if (!response.success) {
        setError(response.message || 'Signup failed');
        return;
      }

      setSuccess(response.message || 'Signup successful. Please login.');
      setIsSignup(false);
      setFormData({
        employeeId: '',
        password: '',
        fullName: '',
        upiId: '',
      });
    } catch (err) {
      const message =
        err?.response?.data?.message ||
        'Signup failed. Please try again.';
      setError(message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center p-4">
      <div className="w-full max-w-md">
        <div className="glass-card animate-slide-in">
          {/* Logo */}
          <div className="text-center mb-8">
            <div className="inline-flex items-center justify-center w-16 h-16 rounded-2xl bg-gradient-to-br from-blue-500 to-purple-500 mb-4 shadow-lg">
              <FileText className="w-8 h-8 text-white" />
            </div>
            <h1 className="text-3xl font-bold gradient-text">EEMS</h1>
            <p className="text-gray-600 dark:text-gray-400 mt-1">
              Employee Expense Management
            </p>
          </div>

          {/* Error */}
          {error && (
            <div className="mb-4 p-4 rounded-lg bg-red-50 dark:bg-red-900/20 border border-red-200 dark:border-red-800 flex items-start gap-3">
              <AlertCircle className="w-5 h-5 text-red-600 dark:text-red-400" />
              <p className="text-sm text-red-800 dark:text-red-200">
                {error}
              </p>
            </div>
          )}

          {/* Success */}
          {success && (
            <div className="mb-4 p-4 rounded-lg bg-green-50 dark:bg-green-900/20 border border-green-200 dark:border-green-800 flex items-start gap-3">
              <CheckCircle className="w-5 h-5 text-green-600 dark:text-green-400" />
              <p className="text-sm text-green-800 dark:text-green-200">
                {success}
              </p>
            </div>
          )}

          {/* Tabs */}
          <div className="flex gap-2 mb-6 p-1 rounded-lg bg-gray-100 dark:bg-gray-800">
            <button
              onClick={() => {
                setIsSignup(false);
                setError('');
                setSuccess('');
              }}
              className={`flex-1 py-2 px-4 rounded-md ${
                !isSignup
                  ? 'bg-white dark:bg-gray-700 shadow-md text-blue-600'
                  : 'text-gray-600'
              }`}
            >
              Login
            </button>
            <button
              onClick={() => {
                setIsSignup(true);
                setError('');
                setSuccess('');
              }}
              className={`flex-1 py-2 px-4 rounded-md ${
                isSignup
                  ? 'bg-white dark:bg-gray-700 shadow-md text-blue-600'
                  : 'text-gray-600'
              }`}
            >
              Signup
            </button>
          </div>

          {/* Form */}
          <form onSubmit={isSignup ? handleSignup : handleLogin}>
            <div className="space-y-4">
              <input
                type="text"
                name="employeeId"
                value={formData.employeeId}
                onChange={handleChange}
                className="input-glass w-full"
                placeholder="EMP001"
                required
              />

              {isSignup && (
                <>
                  <input
                    type="text"
                    name="fullName"
                    value={formData.fullName}
                    onChange={handleChange}
                    className="input-glass w-full"
                    placeholder="John Doe"
                    required
                  />
                  <input
                    type="text"
                    name="upiId"
                    value={formData.upiId}
                    onChange={handleChange}
                    className="input-glass w-full"
                    placeholder="john@upi"
                    required
                  />
                </>
              )}

              <input
                type="password"
                name="password"
                value={formData.password}
                onChange={handleChange}
                className="input-glass w-full"
                placeholder="••••••••"
                required
              />

              <Button
                type="submit"
                className="w-full"
                loading={loading}
                icon={<LogIn className="w-5 h-5" />}
              >
                {isSignup ? 'Sign Up' : 'Login'}
              </Button>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
};

export default Login;
