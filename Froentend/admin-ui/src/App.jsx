import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { LayoutDashboard, Users, FileText, BarChart3 } from 'lucide-react';

// Shared Components
import { ThemeProvider } from "./shared/context/ThemeContext";
import Navbar from "./shared/components/Navbar";
import Sidebar from "./shared/components/Sidebar";
import ProtectedRoute from './shared/components/ProtectedRoute';

// Admin Components
import Dashboard from './components/Dashboard';
import UserManagement from './components/UserManagement';
import ViewExpenses from './components/ViewExpenses';
import Reports from './components/Reports';

// Auth Component
import Login from './components/Login';

const App = () => {
  const menuItems = [
    {
      label: 'Dashboard',
      path: '/admin/dashboard',
      icon: LayoutDashboard
    },
    {
      label: 'User Management',
      path: '/admin/users',
      icon: Users
    },
    {
      label: 'View Expenses',
      path: '/admin/expenses',
      icon: FileText
    },
    {
      label: 'Reports',
      path: '/admin/reports',
      icon: BarChart3
    }
  ];

  return (
    <ThemeProvider>
      <Router>
        <Routes>
          {/* Public Route */}
          <Route path="/login" element={<Login />} />

          {/* Protected Admin Routes */}
          <Route
            path="/admin/*"
            element={
              <ProtectedRoute allowedRoles={['ADMIN']}>
                <div className="min-h-screen bg-gradient-to-br from-gray-50 via-blue-50 to-purple-50 dark:from-gray-900 dark:via-blue-900/10 dark:to-purple-900/10">
                  <Navbar title="Admin Dashboard" />
                  <Sidebar menuItems={menuItems} />

                  <div className="lg:ml-64 pt-16">
                    <div className="p-6">
                      <Routes>
                        <Route path="dashboard" element={<Dashboard />} />
                        <Route path="users" element={<UserManagement />} />
                        <Route path="expenses" element={<ViewExpenses />} />
                        <Route path="reports" element={<Reports />} />
                        <Route
                          path="*"
                          element={<Navigate to="/admin/dashboard" replace />}
                        />
                      </Routes>
                    </div>
                  </div>
                </div>
              </ProtectedRoute>
            }
          />

          {/* Root redirect */}
          <Route path="/" element={<Navigate to="/login" replace />} />
        </Routes>
      </Router>
    </ThemeProvider>
  );
};

export default App;
