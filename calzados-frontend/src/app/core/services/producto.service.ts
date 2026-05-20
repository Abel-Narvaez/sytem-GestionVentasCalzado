import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ProductoRequest, ProductoResponse } from '../models/producto.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class ProductoService {
  private http = inject(HttpClient);
  private url  = `${environment.apiUrl}/api/v1/productos`;

  getAll(): Observable<ProductoResponse[]> {
    return this.http.get<ProductoResponse[]>(this.url);
  }

  getById(id: number): Observable<ProductoResponse> {
    return this.http.get<ProductoResponse>(`${this.url}/${id}`);
  }

  create(req: ProductoRequest): Observable<ProductoResponse> {
    return this.http.post<ProductoResponse>(this.url, req);
  }

  update(id: number, req: ProductoRequest): Observable<ProductoResponse> {
    return this.http.put<ProductoResponse>(`${this.url}/${id}`, req);
  }

  updatePrecio(id: number, precio: number): Observable<ProductoResponse> {
    return this.http.patch<ProductoResponse>(
      `${this.url}/${id}/precio`,
      null,
      { params: { nuevoPrecio: precio } }
    );
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}