import { Injectable, inject, signal, computed } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { AuthRequest, AuthResponse, UsuarioToken } from '../models/auth.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class AuthService {

  private http   = inject(HttpClient);
  private router = inject(Router);
  private readonly TOKEN_KEY = 'calzados_token';

  token = signal<string | null>(localStorage.getItem(this.TOKEN_KEY));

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

  isLoggedIn = computed(() => !!this.token());
  username   = computed(() => this.usuario()?.sub ?? '');
  isAdmin    = computed(() => this.usuario()?.role === 'ADMIN');

  hasRole(role: string): boolean {
    return this.usuario()?.role === role;
  }

  login(req: AuthRequest): Observable<void> {
    return this.http.post<AuthResponse>(`${environment.apiUrl}/api/v1/auth/login`, req).pipe(
      tap(res => {
        localStorage.setItem(this.TOKEN_KEY, res.token);
        this.token.set(res.token);
      }),
      tap(() => this.router.navigate(['/dashboard']))
    ) as unknown as Observable<void>;
  }

  logout(): void {
    const limpiar = () => {
      localStorage.removeItem(this.TOKEN_KEY);
      this.token.set(null);
      this.router.navigate(['/login']);
    };

    if (!this.token()) {
      limpiar();
      return;
    }

    this.http.post(`${environment.apiUrl}/api/v1/auth/logout`, null).subscribe({
      complete: limpiar,
      error:    limpiar
    });
  }
}