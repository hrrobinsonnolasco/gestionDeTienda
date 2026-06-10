export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  nombre: string;
  email: string;
  password: string;
  rol?: 'CLIENTE' | 'ADMIN';
}

export interface AuthResponse {
  token: string;
  tipo: string;
  email: string;
  rol: string;
}

export interface RegisterResponse {
  id: number;
  nombre: string;
  email: string;
  rol: string;
}

export interface AuthSession {
  token: string;
  email: string;
  rol: string;
}
