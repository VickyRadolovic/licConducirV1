import React from 'react';
import { useAuth } from '../../context/AuthContext';
import { Search } from 'lucide-react';
import './TopBar.css';

export const TopBar = () => {
  const { user } = useAuth();

  const userInitial = user?.nombre ? user.nombre.charAt(0).toUpperCase() : 'U';
  const roleDisplay = user?.rol === 'ADMIN' ? 'ADMINISTRADOR' : 'OPERADOR';

  return (
    <header className="topbar">
      <div className="topbar-search-container">
        <div className="topbar-search">
          <Search size={18} style={{ marginRight: '0.5rem', color: '#64748B' }} />
          <input 
            type="text" 
            placeholder="Buscar titular o licencia..." 
          />
        </div>
      </div>

      <div className="topbar-actions">
        <div className="topbar-profile">
          <div className="topbar-profile-info">
            <div className="topbar-profile-name">{user?.nombre || 'Usuario Administrativo'}</div>
            <div className="topbar-profile-role">{roleDisplay}</div>
          </div>
          <div className="topbar-avatar">{userInitial}</div>
        </div>
      </div>
    </header>
  );
};

