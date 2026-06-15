import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { KeyRound, ShieldAlert, LogIn } from 'lucide-react';
import './Login.css';

export const Login = () => {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [numeroDocumento, setNumeroDocumento] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [isLoading, setIsLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!numeroDocumento.trim()) {
      setError('Por favor ingrese su número de documento.');
      return;
    }
    if (!password.trim()) {
      setError('Por favor ingrese su contraseña.');
      return;
    }

    setIsLoading(true);
    setError('');

    try {
      await login(numeroDocumento.trim(), password);
      navigate('/');
    } catch (err) {
      setError(err.message || 'Credenciales inválidas. Intente nuevamente.');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="login-container">
      <div className="login-card">
        <div className="login-header">
          <div className="login-logo">
            <KeyRound size={32} className="login-logo-icon" />
          </div>
          <h1 className="login-title">LicenciaMunicipal</h1>
          <p className="login-subtitle">Gestión de Licencias de Conducir</p>
        </div>

        {error && (
          <div className="login-error">
            <ShieldAlert size={16} />
            <span>{error}</span>
          </div>
        )}

        <form onSubmit={handleSubmit} className="login-form">
          <div className="form-group">
            <label className="login-label">NÚMERO DE DOCUMENTO</label>
            <input
              type="text"
              className="login-input"
              value={numeroDocumento}
              onChange={(e) => setNumeroDocumento(e.target.value)}
              placeholder="Ej: 35123456"
              disabled={isLoading}
            />
          </div>

          <div className="form-group">
            <label className="login-label">CONTRASEÑA</label>
            <input
              type="password"
              className="login-input"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="••••••••"
              disabled={isLoading}
            />
          </div>

          <button type="submit" className="login-btn" disabled={isLoading}>
            <LogIn size={18} />
            <span>{isLoading ? 'INGRESANDO...' : 'INGRESAR'}</span>
          </button>
        </form>
      </div>
    </div>
  );
};
