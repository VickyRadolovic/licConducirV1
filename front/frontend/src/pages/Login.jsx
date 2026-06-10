import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { KeyRound, ShieldAlert, LogIn, UserCheck } from 'lucide-react';
import './Login.css';

export const Login = () => {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState('ADMIN');
  const [error, setError] = useState('');

  const handleCustomSubmit = (e) => {
    e.preventDefault();
    if (!username.trim()) {
      setError('Por favor ingrese un usuario.');
      return;
    }

    login({
      username: username.toLowerCase().trim(),
      nombre: username,
      rol: role
    });

    navigate('/');
  };

  const handleQuickLogin = (selectedRole) => {
    const isMockAdmin = selectedRole === 'ADMIN';
    login({
      username: isMockAdmin ? 'admin_municipal' : 'operador_nivel_2',
      nombre: isMockAdmin ? 'Administrador General' : 'Operador Juan',
      rol: selectedRole
    });

    // Si es ADMIN, vamos a alta titular. Si es OPERADOR, redirigimos a donde corresponda.
    // Como la única pantalla por ahora es /alta-titular, si ingresa como OPERADOR no tendrá acceso a ella,
    // por lo que intentará verla y será redirigido a 'no autorizado' o a '/'
    navigate('/');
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

        <form onSubmit={handleCustomSubmit} className="login-form">
          <div className="form-group">
            <label className="login-label">USUARIO</label>
            <input
              type="text"
              className="login-input"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="Ej: admin_municipal"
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
            />
          </div>

          <div className="form-group">
            <label className="login-label">ROL ASIGNADO</label>
            <select
              className="login-select"
              value={role}
              onChange={(e) => setRole(e.target.value)}
            >
              <option value="ADMIN">Administrador (Permiso total)</option>
              <option value="OPERADOR">Operador (Permisos limitados)</option>
            </select>
          </div>

          <button type="submit" className="login-btn">
            <LogIn size={18} />
            <span>INGRESAR</span>
          </button>
        </form>

        <div className="login-divider">
          <span>O ACCESO RÁPIDO PARA PRUEBAS</span>
        </div>

        <div className="quick-access">
          <button
            type="button"
            className="quick-btn admin-quick-btn"
            onClick={() => handleQuickLogin('ADMIN')}
          >
            <UserCheck size={16} />
            <span>Simular Administrador</span>
          </button>
          <button
            type="button"
            className="quick-btn operator-quick-btn"
            onClick={() => handleQuickLogin('OPERADOR')}
          >
            <UserCheck size={16} />
            <span>Simular Operador</span>
          </button>
        </div>
      </div>
    </div>
  );
};
