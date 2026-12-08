export type Role = 'ADMIN' | 'ANALYST' | 'VIEWER';

// LoginResponse del backend: lo que devuelve POST /api/auth/login
export interface LoginResponse {
  token: string;
  tokenType: 'Bearer';
  username: string;
  role: Role;
}

// Lo que guarda el cliente mientras dura la sesión
export interface Session {
  token: string;
  username: string;
  role: Role;
  expiresAt: number; // milisegundos; se saca del campo "exp" del token JWT
}
