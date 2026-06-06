import React from 'react';
import './Input.css';

export const Input = ({ 
  label, 
  id, 
  error, 
  className = '', 
  type = 'text',
  ...props 
}) => {
  return (
    <div className={`input-group input-wrapper ${className}`}>
      {label && (
        <label htmlFor={id} className="input-label">
          {label}
        </label>
      )}
      <input 
        id={id} 
        type={type}
        className={`input-control ${error ? 'input-error' : ''}`} 
        {...props} 
      />
      {error && <span className="error-message">{error}</span>}
    </div>
  );
};
