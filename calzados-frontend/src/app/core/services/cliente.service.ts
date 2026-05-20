import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ClienteRequest, ClienteResponse } from '../models/cliente.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class ClienteService {
  private http = inject(HttpClient);
  private url  = `${environment.apiUrl}/api/v1/clientes`;

  getAll(): Observable<ClienteResponse[]> {
    return this.http.get<ClienteResponse[]>(this.url);
  }

  getById(id: number): Observable<ClienteResponse> {
    return this.http.get<ClienteResponse>(`${this.url}/${id}`);
  }

  getByDocumento(doc: string): Observable<ClienteResponse> {
    return this.http.get<ClienteResponse>(`${this.url}/documento/${doc}`);
  }

  create(req: ClienteRequest): Observable<ClienteResponse> {
    return this.http.post<ClienteResponse>(this.url, req);
  }

  update(id: number, req: ClienteRequest): Observable<ClienteResponse> {
    return this.http.put<ClienteResponse>(`${this.url}/${id}`, req);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}