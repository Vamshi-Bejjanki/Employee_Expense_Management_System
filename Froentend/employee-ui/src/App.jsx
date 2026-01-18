import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { ThemeProvider } from '../shared/context/ThemeContext';
import ProtectedRoute from '../shared/components/ProtectedRoute';
import { ROLES } from '../shared/utils/roleHelper';
import Login from '../components/Login';
import Dashboard from '../components/Dashboard';
import AddExpense from '../components/AddExpense';
import SubmittedExpenses from '../components/SubmittedExpenses';
import ExpenseStatus from '../components/ExpenseStatus';

function App() {
  return (
    <ThemeProvider>
      <BrowserRouter>
        <Routes>
          {/* Public Routes */}
          <Route path="/login" element={<Login />} />
          
          {/* Protected Employee Routes */}
          <Route
            path="/dashboard"
            element={
              <ProtectedRoute allowedRoles={[ROLES.EMPLOYEE]}>
                <Dashboard />
              </ProtectedRoute>
            }
          />
          <Route
            path="/add-expense"
            element={
              <ProtectedRoute allowedRoles={[ROLES.EMPLOYEE]}>
                <AddExpense />
              </ProtectedRoute>
            }
          />
          <Route
            path="/expenses"
            element={
              <ProtectedRoute allowedRoles={[ROLES.EMPLOYEE]}>
                <SubmittedExpenses />
              </ProtectedRoute>
            }
          />
          <Route
            path="/expense-status/:id"
            element={
              <ProtectedRoute allowedRoles={[ROLES.EMPLOYEE]}>
                <ExpenseStatus />
              </ProtectedRoute>
            }
          />

          {/* Default redirect */}
          <Route path="/" element={<Navigate to="/dashboard" replace />} />
          <Route path="*" element={<Navigate to="/dashboard" replace />} />
        </Routes>
      </BrowserRouter>
    </ThemeProvider>
  );
}

export default App;