import React from 'react';
import './TopBar.css';

export const TopBar = () => {
  return (
    <header className="topbar">
      <div className="topbar-search-container">
        <div className="topbar-search">
          <span style={{ marginRight: '0.5rem', color: '#64748B' }}>🔍</span>
          <input 
            type="text" 
            placeholder="Buscar titular o licencia..." 
          />
        </div>
      </div>

      <div className="topbar-actions">
        <span className="topbar-notification">🔔</span>
        <div className="topbar-profile">
          <div className="topbar-profile-info">
            <div className="topbar-profile-name">Usuario Administrativo</div>
            <div className="topbar-profile-role">OPERADOR NIVEL 2</div>
          </div>
          <div className="topbar-avatar">U</div>
        </div>
      </div>
    </header>
  );
};
