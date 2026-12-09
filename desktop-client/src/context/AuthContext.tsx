import { useCallback, useEffect, useMemo, useState } from 'react';
import type { ReactNode } from 'react';

import type { Role, Session } from '../models/auth.model';
import { SESSION_EXPIRED_EVENT } from '../services/api';
import { login as loginRequest } from '../services/auth.service';
import { clearSession, loadSession, saveSession } from '../services/session.service';

import { AuthContext } from './auth-context';

// Envuelve toda la app y guarda quién ha iniciado sesión.
export function AuthProvider({ children }: { children: ReactNode }): React.JSX.Element {
  const [session, setSession] = useState<Session | null>(() => loadSession());

  const logout = useCallback(() => {
    clearSession();
    setSession(null);
  }, []);

  const login = useCallback(async (username: string, password: string) => {
    const response = await loginRequest(username, password);
    setSession(saveSession(response));
  }, []);

  const hasRole = useCallback((...roles: Role[]) => session !== null && roles.includes(session.role), [session]);

  // Escucha la "alarma" de api.ts: si el backend responde 401, se cierra la sesión.
  // El return quita el listener al desmontar (sin él habría una fuga de memoria).
  useEffect(() => {
    window.addEventListener(SESSION_EXPIRED_EVENT, logout);
    return () => window.removeEventListener(SESSION_EXPIRED_EVENT, logout);
  }, [logout]);

  const value = useMemo(() => ({ session, login, logout, hasRole }), [session, login, logout, hasRole]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
