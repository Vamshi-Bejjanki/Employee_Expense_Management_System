import { getUserData } from './tokenHelper';

// Available roles in the system
export const ROLES = {
  ADMIN: 'ADMIN',
  EMPLOYEE: 'EMPLOYEE',
  MANAGER: 'MANAGER',
  FINANCE: 'FINANCE',
};

// Get current user's role
export const getCurrentUserRole = () => {
  const userData = getUserData();
  return userData?.role || null;
};

// Check if user has specific role
export const hasRole = (role) => {
  const userRole = getCurrentUserRole();
  if (!userRole || !role) return false;
  return userRole === role;
};

// Check if user has any of the specified roles
export const hasAnyRole = (roles = []) => {
  const userRole = getCurrentUserRole();
  if (!userRole || !Array.isArray(roles) || roles.length === 0) {
    return false;
  }
  return roles.includes(userRole);
};

// Get dashboard path based on role
export const getDashboardPath = (role) => {
  const paths = {
    [ROLES.ADMIN]: '/admin/dashboard',
    [ROLES.EMPLOYEE]: '/employee/dashboard',
    [ROLES.MANAGER]: '/manager/dashboard',
    [ROLES.FINANCE]: '/finance/dashboard',
  };
  return paths[role] || '/login';
};

// Get role display name
export const getRoleDisplayName = (role) => {
  const displayNames = {
    [ROLES.ADMIN]: 'Administrator',
    [ROLES.EMPLOYEE]: 'Employee',
    [ROLES.MANAGER]: 'Manager',
    [ROLES.FINANCE]: 'Finance Department',
  };
  return displayNames[role] || role;
};

// Get role color (for badges)
export const getRoleColor = (role) => {
  const colors = {
    [ROLES.ADMIN]:
      'bg-purple-100 text-purple-800 dark:bg-purple-900 dark:text-purple-200',
    [ROLES.EMPLOYEE]:
      'bg-blue-100 text-blue-800 dark:bg-blue-900 dark:text-blue-200',
    [ROLES.MANAGER]:
      'bg-green-100 text-green-800 dark:bg-green-900 dark:text-green-200',
    [ROLES.FINANCE]:
      'bg-yellow-100 text-yellow-800 dark:bg-yellow-900 dark:text-yellow-200',
  };
  return (
    colors[role] ||
    'bg-gray-100 text-gray-800 dark:bg-gray-900 dark:text-gray-200'
  );
};
