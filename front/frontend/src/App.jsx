import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate, Outlet } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { Sidebar } from './components/layout/Sidebar';
import { TopBar } from './components/layout/TopBar';
import { AltaTitular } from './pages/AltaTitular';
import { Login } from './pages/Login';
import { NoAutorizado } from './pages/NoAutorizado';
import { ProtectedRoute } from './components/ProtectedRoute';
import './App.css';

// Layout del Dashboard privado con Sidebar y TopBar
const DashboardLayout = () => {
  const { user } = useAuth();

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  return (
    <div className="app-container">
      <Sidebar />
      <div className="app-content">
        <TopBar />
        <main className="app-main">
          <Outlet />
        </main>
      </div>
    </div>
  );
};

function AppContent() {
  return (
    <Routes>
      {/* Rutas Públicas */}
      <Route path="/login" element={<Login />} />

      {/* Rutas Privadas */}
      <Route element={<DashboardLayout />}>
        {/* Ruta raíz redirige a alta-titular */}
        <Route path="/" /*element={<Navigate to="/alta-titular" replace />} */ />
        <Route path="/no-autorizado" element={<NoAutorizado />} />

        {/* Solo administradores pueden dar de alta titulares */}
        <Route element={<ProtectedRoute allowedRoles={['ADMIN']} />}>
          <Route path="/alta-titular" element={<AltaTitular />} />
        </Route>

        {/* Rutas placeholder para simular que hay más secciones */}
        <Route path="/inicio" element={<div style={{ padding: '2rem' }}><h1>Inicio</h1><p>Bienvenido al sistema de licencias.</p></div>} />
        <Route path="/emitir-licencia" element={<div style={{ padding: '2rem' }}><h1>Emitir Licencia</h1><p>Módulo de emisión de licencias.</p></div>} />
        <Route path="/licencias-vigentes" element={<div style={{ padding: '2rem' }}><h1>Licencias Vigentes</h1><p>Módulo de consulta de licencias.</p></div>} />
      </Route>
    </Routes>
  );
}

function App() {
  return (
    <AuthProvider>
      <Router>
        <AppContent />
      </Router>
    </AuthProvider>
  );
}

export default App;

