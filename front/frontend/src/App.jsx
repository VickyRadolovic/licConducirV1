import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { Sidebar } from './components/layout/Sidebar';
import { TopBar } from './components/layout/TopBar';
import { AltaTitular } from './pages/AltaTitular';
import './App.css';

function App() {
  return (
    <Router>
      <div className="app-container">
        <Sidebar />
        
        <div className="app-content">
          <TopBar />
          <main className="app-main">
            <Routes>
              <Route path="/" element={<Navigate to="/alta-titular" replace />} />
              <Route path="/alta-titular" element={<AltaTitular />} />
              {/* <Route path="/inicio" element={<Inicio />} /> */}
              {/* <Route path="/emitir-licencia" element={<EmitirLicencia />} /> */}
              {/* <Route path="/licencias-vigentes" element={<LicenciasVigentes />} /> */}
            </Routes>
          </main>
        </div>
      </div>
    </Router>
  );
}

export default App;
