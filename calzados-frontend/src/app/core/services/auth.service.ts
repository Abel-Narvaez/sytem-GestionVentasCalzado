import { Injectable, inject, signal, computed } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { AuthRequest, AuthResponse, UsuarioToken } from '../models/auth.model';

@Injectable({ providedIn: 'root' })
export class AuthService {

  private http   = inject(HttpClient);
  private router = inject(Router);
  private readonly TOKEN_KEY = 'calzados_token';

  // Signal que guarda el token actual
  token = signal<string | null>(localStorage.getItem(this.TOKEN_KEY));

  // Computed: decodifica el token y retorna los datos del usuario
  usuario = computed<UsuarioToken | null>(() => {
    const t = this.token();
    if (!t) return null;
    try {
      const payload = t.split('.')[1];
      return JSON.parse(atob(payload)) as UsuarioToken;
    } catch {
      return null;
    }
  });

  // Computed: shortcuts útiles en los componentes
  isLoggedIn = computed(() => !!this.token());
  username   = computed(() => this.usuario()?.sub ?? '');
  isAdmin    = computed(() => this.usuario()?.role === 'ADMIN');

  hasRole(role: string): boolean {
    return this.usuario()?.role === role;
  }

  login(req: AuthRequest): Observable<void> {
    return this.http.post<AuthResponse>('/api/v1/auth/login', req).pipe(
      tap(res => {
        localStorage.setItem(this.TOKEN_KEY, res.token);
        this.token.set(res.token);
      }),
      // Convertimos la respuesta a void: el componente no necesita el token
      tap(() => this.router.navigate(['/dashboard']))
    ) as unknown as Observable<void>;
  }

  logout(): void {
    localStorage.removeItem(this.TOKEN_KEY);
    this.token.set(null);
    this.router.navigate(['/login']);
  }
}