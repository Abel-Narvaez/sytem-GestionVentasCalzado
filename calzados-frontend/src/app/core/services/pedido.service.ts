import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PedidoRequest, PedidoResponse, EstadoPedido } from '../models/pedido.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class PedidoService {
  private http = inject(HttpClient);
  private url  = `${environment.apiUrl}/api/v1/pedidos`;

  getAll(): Observable<PedidoResponse[]> {
    return this.http.get<PedidoResponse[]>(this.url);
  }

  getByEstado(estado: EstadoPedido): Observable<PedidoResponse[]> {
    return this.http.get<PedidoResponse[]>(`${this.url}/estado/${estado}`);
  }

  create(req: PedidoRequest): Observable<PedidoResponse> {
    return this.http.post<PedidoResponse>(this.url, req);
  }

  cambiarEstado(id: number, nuevoEstado: EstadoPedido): Observable<PedidoResponse> {
    return this.http.patch<PedidoResponse>(
      `${this.url}/${id}/estado`,
      null,
      { params: { nuevoEstado } }
    );
  }
}