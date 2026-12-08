import type { LoginResponse, Session } from '../models/auth.model';

// Guarda la sesión en sessionStorage: se borra sola al cerrar la pestaña (decisión de seguridad, ver DECISIONES).
const KEY = 'vulnfollowup.session';

// Lee la caducidad ("exp", en segundos) del token JWT. Solo la lee: la firma la comprueba el backend.
function readExpiry(token: string): number {
  try {
    const payload = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
    return typeof payload.exp === 'number' ? payload.exp * 1000 : 0;
  } catch {
    return 0;
  }
}

export function saveSession(login: LoginResponse): Session {
  const session: Session = {
    token: login.token,
    username: login.username,
    role: login.role,
    expiresAt: readExpiry(login.token),
  };
  sessionStorage.setItem(KEY, JSON.stringify(session));
  return session;
}

// Devuelve la sesión solo si existe y no ha caducado.
export function loadSession(): Session | null {
  const raw = sessionStorage.getItem(KEY);
  if (!raw) return null;
  const session = JSON.parse(raw) as Session;
  if (session.expiresAt <= Date.now()) {
    clearSession();
    return null;
  }
  return session;
}

export function clearSession(): void {
  sessionStorage.removeItem(KEY);
}
