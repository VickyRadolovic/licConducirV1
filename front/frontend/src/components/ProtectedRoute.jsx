import React from 'react';
import { Navigate, Outlet } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export const ProtectedRoute = ({ allowedRoles }) => {
  const { user } = useAuth();

  // Si no está logueado, redirigir al login
  if (!user) {
    return <Navigate to="/login" replace />;
  }

  // Si requiere roles específicos y el usuario no tiene el rol permitido, redirigir a no autorizado
  if (allowedRoles && !allowedRoles.includes(user.rol)) {
    return <Navigate to="/no-autorizado" replace />;
  }

  // Si pasa las validaciones, renderiza las rutas hijas
  return <Outlet />;
};
