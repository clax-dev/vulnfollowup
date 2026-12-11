import { createContext, useContext } from 'react';

import type { Role, Session } from '../models/auth.model';

// Lo que ofrece la sesión a toda la app (en Angular sería un servicio "providedIn: root" con signals).
export interface AuthContextValue {
  session: Session | null;
  login: (username: string, password: string) => Promise<void>;
  logout: () => void;
  hasRole: (...roles: Role[]) => boolean;
}

export const AuthContext = createContext<AuthContextValue | null>(null);

// Hook para leer la sesión desde cualquier componente.
export function useAuth(): AuthContextValue {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth debe usarse dentro de <AuthProvider>');
  return context;
}
