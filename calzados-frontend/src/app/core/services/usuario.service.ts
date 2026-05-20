import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthResponse } from '../models/auth.model';
import { environment } from '../../../environments/environment';

export interface RegisterRequest {
  username: string;
  password: string;
  role: 'ADMIN' | 'VENDEDOR';
}

export interface UsuarioResponse {
  id: number;
  username: string;
  role: 'ADMIN' | 'VENDEDOR';
}

@Injectable({ providedIn: 'root' })
export class UsuarioService {
  private http     = inject(HttpClient);
  private urlAuth  = `${environment.apiUrl}/api/v1/auth`;
  private urlUsers = `${environment.apiUrl}/api/v1/usuarios`;

  registrar(req: RegisterRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.urlAuth}/register`, req);
  }

  getAll(): Observable<UsuarioResponse[]> {
    return this.http.get<UsuarioResponse[]>(this.urlUsers);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.urlUsers}/${id}`);
  }

  cambiarPassword(id: number, nuevaPassword: string): Observable<void> {
    return this.http.patch<void>(`${this.urlUsers}/${id}/password`, { nuevaPassword });
  }
}