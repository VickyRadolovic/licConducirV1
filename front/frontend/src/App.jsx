import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate, Outlet } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { Sidebar } from './components/layout/Sidebar';
import { TopBar } from './components/layout/TopBar';
import { AltaTitular } from './pages/AltaTitular';
import { AltaUsuario } from './pages/AltaUsuario';
import { EmitirLicencia } from './pages/EmitirLicencia';
import { Login } from './pages/Login';
import { NoAutorizado } from './pages/NoAutorizado';
import { ProtectedRoute } from './components/ProtectedRoute';
import './App.css';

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
        <Route path="/" element={<div style={{ padding: '2rem' }}><h1>Inicio</h1><p>Bienvenido al sistema de licencias.</p></div>} />
        <Route path="/inicio" element={<div style={{ padding: '2rem' }}><h1>Inicio</h1><p>Bienvenido al sistema de licencias.</p></div>} />
        <Route path="/no-autorizado" element={<NoAutorizado />} />

        {/* Administradores e inspectores pueden dar de alta titulares y emitir licencias */}
        <Route element={<ProtectedRoute allowedRoles={['ADMIN', 'INSPECTOR']} />}>
          <Route path="/alta-titular" element={<AltaTitular />} />
          <Route path="/emitir-licencia" element={<EmitirLicencia />} />
        </Route>

        {/* Solo administradores pueden dar de alta usuarios */}
        <Route element={<ProtectedRoute allowedRoles={['ADMIN']} />}>
          <Route path="/alta-usuario" element={<AltaUsuario />} />
        </Route>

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
