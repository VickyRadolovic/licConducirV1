import React from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { 
  Home, 
  FileText, 
  UserPlus, 
  ClipboardList, 
  Settings, 
  HelpCircle, 
  LogOut 
} from 'lucide-react';
import './Sidebar.css';

export const Sidebar = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  // Definimos todos los ítems de menú
  const menuItems = [
    { label: 'Inicio', icon: <Home size={18} />, path: '/inicio', roles: ['ADMIN', 'INSPECTOR'] },
    { label: 'Alta Titular', icon: <UserPlus size={18} />, path: '/alta-titular', roles: ['ADMIN', 'INSPECTOR'] },
    { label: 'Alta Usuario', icon: <Settings size={18} />, path: '/alta-usuario', roles: ['ADMIN'] },
    { label: 'Emitir Licencia', icon: <FileText size={18} />, path: '/emitir-licencia', roles: ['ADMIN', 'INSPECTOR'] },
    { label: 'Licencias Vigentes', icon: <ClipboardList size={18} />, path: '/licencias-vigentes', roles: ['ADMIN'] },
  ];

  // Filtramos los ítems del menú según el rol del usuario logueado
  const filteredMenuItems = menuItems.filter(item => 
    !item.roles || (user && item.roles.includes(user.rol))
  );

  const handleLogoutClick = () => {
    logout();
    navigate('/login');
  };

  return (
    <aside className="sidebar">
      <div className="sidebar-header">
        <h2 className="sidebar-title">LicenciaMunicipal</h2>
        <span className="sidebar-subtitle">Gestión Administrativa</span>
      </div>
      
      <nav className="sidebar-nav">
        <ul className="sidebar-list">
          {filteredMenuItems.map((item, index) => (
            <li key={index}>
              <NavLink 
                to={item.path} 
                className={({ isActive }) => isActive ? 'sidebar-link active' : 'sidebar-link'}
              >
                <span className="sidebar-link-icon">{item.icon}</span>
                <span>{item.label}</span>
              </NavLink>
            </li>
          ))}
        </ul>
      </nav>

      <div className="sidebar-footer">
        <ul className="sidebar-footer-list">
          <li className="sidebar-footer-item">
            <Settings size={16} />
            <span>Configuración</span>
          </li>
          <li className="sidebar-footer-item">
            <HelpCircle size={16} />
            <span>Ayuda</span>
          </li>
          <li 
            className="sidebar-footer-item sidebar-footer-logout"
            onClick={handleLogoutClick}
          >
            <LogOut size={16} />
            <span>Cerrar Sesión</span>
          </li>
        </ul>
      </div>
    </aside>
  );
};

