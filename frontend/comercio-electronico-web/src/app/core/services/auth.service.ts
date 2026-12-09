import { Injectable, computed, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { LoginRequest, SesionAutenticada } from '../models/sesion-autenticada.model';

const STORAGE_KEY = 'comercio-electronico.session';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly sessionState = signal<SesionAutenticada | null>(this.readSession());
  readonly session = this.sessionState.asReadonly();
  readonly isAuthenticated = computed(() => !!this.sessionState()?.token);
  readonly isAdministrator = computed(
    () =>
      this.sessionState()?.roles.some(
        (role) => role === 'ADMINISTRADOR' || role === 'ROLE_ADMINISTRADOR',
      ) ?? false,
  );

  constructor(private readonly http: HttpClient) {}

  login(credentials: LoginRequest): Observable<SesionAutenticada> {
    return this.http.post<SesionAutenticada>('/api/v1/auth/login', credentials).pipe(
      tap((session) => {
        this.sessionState.set(session);
        sessionStorage.setItem(STORAGE_KEY, JSON.stringify(session));
      }),
    );
  }

  logout(): void {
    sessionStorage.removeItem(STORAGE_KEY);
    this.sessionState.set(null);
  }

  private readSession(): SesionAutenticada | null {
    try {
      const raw = sessionStorage.getItem(STORAGE_KEY);
      if (!raw) return null;
      const session = JSON.parse(raw) as SesionAutenticada;
      if (!session.token || !session.expiraEnSegundos) return null;
      return session;
    } catch {
      return null;
    }
  }
}
