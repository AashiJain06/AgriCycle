import { createContext, useContext, useEffect, useState } from 'react';
import api from './api';

const AuthCtx = createContext(null);

export const homeFor = (role) =>
  role === 'FARMER' ? '/farmer' : role === 'INDUSTRY' ? '/industry' : '/admin';

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try {
      return JSON.parse(localStorage.getItem('user'));
    } catch {
      return null;
    }
  });

  const login = (token, u) => {
    localStorage.setItem('token', token);
    localStorage.setItem('user', JSON.stringify(u));
    setUser(u);
  };

  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setUser(null);
  };

  const refresh = async () => {
    try {
      const { data } = await api.get('/me');
      localStorage.setItem('user', JSON.stringify(data));
      setUser(data);
    } catch {
      /* interceptor handles 401 */
    }
  };

  useEffect(() => {
    if (localStorage.getItem('token')) refresh();
  }, []);

  return <AuthCtx.Provider value={{ user, login, logout, refresh }}>{children}</AuthCtx.Provider>;
}

export const useAuth = () => useContext(AuthCtx);
