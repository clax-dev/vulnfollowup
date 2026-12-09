import { clearSession, loadSession } from './session.service';

// La URL del backend sale de una variable de entorno (.env.local en local, ajustes del proyecto en Vercel).
export const API_URL: string = import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api';

// Error con el código HTTP y el mensaje del backend (formato ProblemDetail: { status, detail }).
export class ApiError extends Error {
  constructor(
    public readonly status: number,
    message: string,
  ) {
    super(message);
  }
}

// Aviso para toda la app de que la sesión ya no vale (401). Lo escucha el contexto de sesión.
export const SESSION_EXPIRED_EVENT = 'vulnfollowup:session-expired';

// El "interceptor": TODAS las peticiones a la API pasan por aquí.
export async function apiFetch<T>(path: string, options: RequestInit = {}): Promise<T> {
  const session = loadSession();
  const headers = new Headers(options.headers);
  headers.set('Content-Type', 'application/json');
  if (session) headers.set('Authorization', `Bearer ${session.token}`);

  const response = await fetch(`${API_URL}${path}`, { ...options, headers });

  if (response.status === 401 && session) {
    clearSession();
    window.dispatchEvent(new Event(SESSION_EXPIRED_EVENT));
  }
  if (!response.ok) {
    let detail = `Error ${response.status}`;
    try {
      const body = await response.json();
      detail = body.detail ?? body.message ?? detail;
    } catch {
      /* respuesta sin cuerpo JSON */
    }
    throw new ApiError(response.status, detail);
  }
  return (response.status === 204 ? undefined : await response.json()) as T;
}
