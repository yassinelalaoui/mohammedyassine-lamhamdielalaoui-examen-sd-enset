import React, { createContext, useContext, useState } from 'react';
import { SESSION_STORAGE_KEY, getStoredSession } from '../api/httpClient';
import { UserRole, UserSession } from '../types/banking';

interface AuthContextValue {
  session: UserSession | null;
  login: (clientId: string, displayName: string, role: UserRole) => void;
  logout: () => void;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [session, setSession] = useState<UserSession | null>(() => getStoredSession());

  const login = (clientId: string, displayName: string, role: UserRole) => {
    const nextSession: UserSession = {
      clientId: clientId.trim(),
      displayName: displayName.trim(),
      role,
    };
    localStorage.setItem(SESSION_STORAGE_KEY, JSON.stringify(nextSession));
    setSession(nextSession);
  };

  const logout = () => {
    localStorage.removeItem(SESSION_STORAGE_KEY);
    setSession(null);
  };

  return (
    <AuthContext.Provider value={{ session, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
};

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth doit être utilisé à l’intérieur de AuthProvider');
  }
  return ctx;
}
