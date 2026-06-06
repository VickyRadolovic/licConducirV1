import React from 'react';
import './Select.css';

export const Select = ({ 
  label, 
  id, 
  options = [], 
  error, 
  className = '', 
  ...props 
}) => {
  return (
    <div className={`input-group select-wrapper ${className}`}>
      {label && (
        <label htmlFor={id} className="select-label">
          {label}
        </label>
      )}
      <select 
        id={id} 
        className={`select-control ${error ? 'select-error' : ''}`}
        {...props}
      >
        <option value="">Seleccione una opción...</option>
        {options.map((opt) => (
          <option key={opt.value} value={opt.value}>
            {opt.label}
          </option>
        ))}
      </select>
      {error && <span className="error-message">{error}</span>}
    </div>
  );
};
