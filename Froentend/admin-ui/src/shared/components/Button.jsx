import React from 'react';

const Button = ({
  children,
  variant = 'primary',
  size = 'md',
  onClick,
  disabled = false,
  loading = false,
  icon = null,
  className = '',
  type = 'button',
}) => {
  const baseClasses = `
    inline-flex items-center justify-center gap-2 
    font-medium rounded-lg transition-all duration-200
    focus:outline-none focus:ring-2 focus:ring-offset-2
    disabled:opacity-50 disabled:cursor-not-allowed
  `;

  const variants = {
    primary: `
      bg-gradient-to-r from-blue-600 to-purple-600 
      text-white hover:shadow-lg hover:scale-105
      focus:ring-blue-500
    `,
    secondary: `
      bg-gray-200 dark:bg-gray-700 
      text-gray-900 dark:text-white 
      hover:bg-gray-300 dark:hover:bg-gray-600
      focus:ring-gray-500
    `,
    success: `
      bg-gradient-to-r from-green-500 to-emerald-500 
      text-white hover:shadow-lg hover:scale-105
      focus:ring-green-500
    `,
    danger: `
      bg-gradient-to-r from-red-500 to-pink-500 
      text-white hover:shadow-lg hover:scale-105
      focus:ring-red-500
    `,
    outline: `
      border-2 border-blue-600 dark:border-blue-400 
      text-blue-600 dark:text-blue-400 
      hover:bg-blue-50 dark:hover:bg-blue-900/20
      focus:ring-blue-500
    `,
    ghost: `
      text-gray-700 dark:text-gray-300 
      hover:bg-gray-100 dark:hover:bg-gray-800
      focus:ring-gray-500
    `,
  };

  const sizes = {
    sm: 'px-3 py-1.5 text-sm',
    md: 'px-4 py-2 text-base',
    lg: 'px-6 py-3 text-lg',
  };

  return (
    <button
      type={type}
      onClick={onClick}
      disabled={disabled || loading}
      className={`
        ${baseClasses}
        ${variants[variant]}
        ${sizes[size]}
        ${className}
      `}
    >
      {loading && (
        <svg
          className="animate-spin h-4 w-4"
          xmlns="http://www.w3.org/2000/svg"
          fill="none"
          viewBox="0 0 24 24"
        >
          <circle
            className="opacity-25"
            cx="12"
            cy="12"
            r="10"
            stroke="currentColor"
            strokeWidth="4"
          ></circle>
          <path
            className="opacity-75"
            fill="currentColor"
            d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"
          ></path>
        </svg>
      )}
      {icon && !loading && icon}
      {children}
    </button>
  );
};

export default Button;