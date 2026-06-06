import React from 'react';
import { NavLink } from 'react-router-dom';
import './Sidebar.css';

export const Sidebar = () => {
  const menuItems = [
    { label: 'Inicio', icon: '🏠', path: '/inicio' },
    { label: 'Emitir Licencia', icon: '📄', path: '/emitir-licencia' },
    { label: 'Alta Titular', icon: '👤+', path: '/alta-titular' },
    { label: 'Licencias Vigentes', icon: '📋', path: '/licencias-vigentes' },
  ];

  return (
    <aside className="sidebar">
      <div className="sidebar-header">
        <h2 className="sidebar-title">LicenciaMunicipal</h2>
        <span className="sidebar-subtitle">Gestión Administrativa</span>
      </div>
      
      <nav className="sidebar-nav">
        <ul className="sidebar-list">
          {menuItems.map((item, index) => (
            <li key={index}>
              <NavLink 
                to={item.path} 
                className={({ isActive }) => isActive ? 'sidebar-link active' : 'sidebar-link'}
              >
                <span>{item.icon}</span>
                <span>{item.label}</span>
              </NavLink>
            </li>
          ))}
        </ul>
      </nav>

      <div className="sidebar-footer">
        <ul className="sidebar-footer-list">
          <li className="sidebar-footer-item">⚙️ Configuración</li>
          <li className="sidebar-footer-item">❓ Ayuda</li>
          <li className="sidebar-footer-item sidebar-footer-logout">Cerrar Sesión</li>
        </ul>
      </div>
    </aside>
  );
};
