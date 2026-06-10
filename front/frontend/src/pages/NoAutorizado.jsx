import React from 'react';
import { useNavigate } from 'react-router-dom';
import { ShieldAlert, ArrowLeft } from 'lucide-react';

export const NoAutorizado = () => {
  const navigate = useNavigate();

  const containerStyle = {
    display: 'flex',
    flexDirection: 'column',
    justifyContent: 'center',
    alignItems: 'center',
    minHeight: '70vh',
    textAlign: 'center',
    padding: '2rem',
  };

  const cardStyle = {
    backgroundColor: '#fff',
    border: '1px solid #E2E8F0',
    borderRadius: '12px',
    padding: '3rem 2rem',
    maxWidth: '480px',
    width: '100%',
    boxShadow: '0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06)',
  };

  const iconStyle = {
    color: '#EF4444',
    marginBottom: '1.5rem',
  };

  const titleStyle = {
    fontSize: '1.75rem',
    fontWeight: 'bold',
    color: '#0F172A',
    marginBottom: '0.75rem',
  };

  const textStyle = {
    color: '#64748B',
    fontSize: '0.95rem',
    lineHeight: '1.6',
    marginBottom: '2rem',
  };

  const btnStyle = {
    backgroundColor: '#0F172A',
    color: '#fff',
    border: 'none',
    borderRadius: '8px',
    padding: '0.75rem 1.5rem',
    fontSize: '0.95rem',
    fontWeight: 'bold',
    cursor: 'pointer',
    display: 'inline-flex',
    alignItems: 'center',
    gap: '0.5rem',
    transition: 'background-color 0.2s',
  };

  return (
    <div style={containerStyle}>
      <div style={cardStyle}>
        <ShieldAlert size={64} style={iconStyle} />
        <h1 style={titleStyle}>Acceso Denegado</h1>
        <p style={textStyle}>
          No tienes los permisos administrativos necesarios para acceder a esta sección del sistema. 
          Si consideras que esto es un error, ponte en contacto con el administrador de sistemas.
        </p>
        <button 
          style={btnStyle}
          onClick={() => navigate('/')}
          onMouseOver={(e) => e.currentTarget.style.backgroundColor = '#1E293B'}
          onMouseOut={(e) => e.currentTarget.style.backgroundColor = '#0F172A'}
        >
          <ArrowLeft size={16} />
          <span>Volver al Inicio</span>
        </button>
      </div>
    </div>
  );
};
