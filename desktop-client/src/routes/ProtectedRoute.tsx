import type { ReactNode } from 'react';
import { Navigate, useLocation } from 'react-router-dom';

import { useAuth } from '../context/auth-context';
import type { Role } from '../models/auth.model';

// Guard de rutas (= CanActivateFn / CanMatchFn de Angular).
// - Sin sesión: al login, guardando la ruta de origen en ?returnUrl=
// - Sin el rol necesario: a /unauthorized
// Es comodidad para el usuario: la seguridad real la pone el backend (401/403).
export function ProtectedRoute({ children, roles }: { children: ReactNode; roles?: Role[] }): React.JSX.Element {
  const { session, hasRole } = useAuth();
  const location = useLocation();

  if (!session) {
    const returnUrl = encodeURIComponent(location.pathname + location.search);
    return <Navigate to={`/login?returnUrl=${returnUrl}`} replace />;
  }
  if (roles && !hasRole(...roles)) {
    return <Navigate to="/unauthorized" replace />;
  }
  return <>{children}</>;
}
