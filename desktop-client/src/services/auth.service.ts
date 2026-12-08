import type { LoginResponse } from '../models/auth.model';

import { apiFetch } from './api';

// POST /api/auth/login: el único endpoint que no lleva token.
export function login(username: string, password: string): Promise<LoginResponse> {
  return apiFetch<LoginResponse>('/auth/login', {
    method: 'POST',
    body: JSON.stringify({ username, password }),
  });
}
