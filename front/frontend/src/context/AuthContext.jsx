import React, { createContext, useState, useContext } from 'react';

const AuthContext = createContext(null);

const API_BASE = 'http://localhost:8080/api';

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(() => {
    const savedUser = localStorage.getItem('user');
    return savedUser ? JSON.parse(savedUser) : null;
  });

  const login = async (numeroDocumento, password) => {
    let response;
    try {
      response = await fetch(`${API_BASE}/usuarios/login`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ numeroDocumento, password }),
      });
    } catch {
      throw new Error('Error de red: no se pudo conectar con el servidor.');
    }

    const data = await response.json().catch(() => null);

    if (!response.ok) {
      throw new Error(data?.message || 'Credenciales inválidas.');
    }

    const userData = {
      id: data.id,
      username: data.numeroDocumento,
      nombre: data.nombre,
      apellido: data.apellido,
      rol: data.rol,
      token: btoa(`${data.numeroDocumento}:${password}`),
    };

    setUser(userData);
    localStorage.setItem('user', JSON.stringify(userData));
    return userData;
  };

  const logout = () => {
    setUser(null);
    localStorage.removeItem('user');
  };

  return (
    <AuthContext.Provider value={{ user, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => useContext(AuthContext);
