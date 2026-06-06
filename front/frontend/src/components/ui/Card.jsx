import React from 'react';
import './Card.css';

export const Card = ({ children, title, className = '', style }) => {
  return (
    <div 
      className={`card card-container ${className}`}
      style={style}
    >
      {title && (
        <div className="card-header card-header-styled">
          <h3 className="card-title">{title}</h3>
        </div>
      )}
      <div className="card-body">
        {children}
      </div>
    </div>
  );
};
