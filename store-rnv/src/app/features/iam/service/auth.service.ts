import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { API_BASE_URL } from '../../../core/config/api.config';
import {
  AuthResponse,
  AuthSession,
  LoginRequest,
  RegisterRequest,
  RegisterResponse,
} from '../models/auth.model';

const SESSION_KEY = 'store-rnv-auth';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_BASE_URL}/auth`;

  readonly session = signal<AuthSession | null>(this.loadSession());

  login(body: LoginRequest, remember = true): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.url}/login`, body).pipe(
      tap((res) => this.saveSession(res, remember)),
    );
  }

  register(body: RegisterRequest): Observable<RegisterResponse> {
    return this.http.post<RegisterResponse>(`${this.url}/register`, body);
  }

  logout(): void {
    localStorage.removeItem(SESSION_KEY);
    sessionStorage.removeItem(SESSION_KEY);
    this.session.set(null);
  }

  isAuthenticated(): boolean {
    return !!this.session()?.token;
  }

  isAdmin(): boolean {
    return this.session()?.rol === 'ADMIN';
  }

  canManage(): boolean {
    return this.isAdmin();
  }
  /** Ruta por defecto según rol (hasta exista /tienda). */
  getHomeRoute(): string {
    return this.isAdmin() ? '/usuarios' : '/tienda';
  }

  getToken(): string | null {
    return this.session()?.token ?? null;
  }

  private saveSession(res: AuthResponse, remember: boolean): void {
    const data: AuthSession = {
      token: res.token,
      email: res.email,
      rol: res.rol,
    };
    localStorage.removeItem(SESSION_KEY);
    sessionStorage.removeItem(SESSION_KEY);
    const storage = remember ? localStorage : sessionStorage;
    storage.setItem(SESSION_KEY, JSON.stringify(data));
    this.session.set(data);
  }

  private loadSession(): AuthSession | null {
    const raw = localStorage.getItem(SESSION_KEY) ?? sessionStorage.getItem(SESSION_KEY);
    if (!raw) {
      return null;
    }
    try {
      return JSON.parse(raw) as AuthSession;
    } catch {
      return null;
    }
  }



}
