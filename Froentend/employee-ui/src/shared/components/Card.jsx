import React from 'react';

const Card = ({
  children,
  className = '',
  hover = false,
  gradient = false,
  onClick = null,
}) => {
  const baseClasses = `
    backdrop-blur-xl 
    bg-white/70 dark:bg-gray-800/70 
    rounded-2xl 
    shadow-lg 
    border border-gray-200/50 dark:border-gray-700/50
    ${hover ? 'hover:shadow-2xl transition-all duration-300 cursor-pointer' : ''}
    ${gradient ? 'bg-gradient-to-br from-white/90 to-gray-100/90 dark:from-gray-800/90 dark:to-gray-900/90' : ''}
    ${className}
  `;

  return (
    <div className={baseClasses} onClick={onClick}>
      {children}
    </div>
  );
};

// Card Header Component
export const CardHeader = ({ children, className = '' }) => {
  return (
    <div className={`p-6 border-b border-gray-200/50 dark:border-gray-700/50 ${className}`}>
      {children}
    </div>
  );
};

// Card Body Component
export const CardBody = ({ children, className = '' }) => {
  return <div className={`p-6 ${className}`}>{children}</div>;
};

// Card Footer Component
export const CardFooter = ({ children, className = '' }) => {
  return (
    <div className={`p-6 border-t border-gray-200/50 dark:border-gray-700/50 ${className}`}>
      {children}
    </div>
  );
};

export default Card;