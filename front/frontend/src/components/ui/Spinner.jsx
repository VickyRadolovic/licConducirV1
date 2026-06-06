import React from 'react';
import './Spinner.css';

export const Spinner = ({ text = 'Cargando...', textStyle = {} }) => {
  return (
    <div className="spinner-wrapper">
      <div className="spinner-circle" />
      {text && <span className="spinner-text" style={textStyle}>{text}</span>}
    </div>
  );
};
