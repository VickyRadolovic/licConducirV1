import React from 'react';
import './Button.css';

export const Button = ({ 
  children, 
  variant = 'primary', 
  type = 'button', 
  disabled = false, 
  className = '', 
  ...props 
}) => {
  const variantClass = variant === 'primary' ? 'btn-primary' : variant === 'secondary' ? 'btn-secondary' : 'btn-default';
  
  return (
    <button 
      type={type}
      disabled={disabled}
      className={`btn ${variantClass} ${className}`}
      {...props}
    >
      {children}
    </button>
  );
};
