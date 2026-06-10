import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../../../core/config/api.config';
import { Producto } from '../models/producto.model';
import { ProductoRequest } from '../models/producto-request.model';

@Injectable({ providedIn: 'root' })
export class ProductoService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_BASE_URL}/productos`;

  getAll(): Observable<Producto[]> {
    return this.http.get<Producto[]>(this.url);
  }

  getById(id: number): Observable<Producto> {
    return this.http.get<Producto>(`${this.url}/${id}`);
  }

  getByCategoria(categoriaId: number): Observable<Producto[]> {
    return this.http.get<Producto[]>(this.url, {
      params: { categoriaId: categoriaId.toString() },
    });
  }

  create(body: ProductoRequest): Observable<Producto> {
    return this.http.post<Producto>(this.url, body);
  }

  update(id: number, body: ProductoRequest): Observable<Producto> {
    return this.http.put<Producto>(`${this.url}/${id}`, body);
  }

  activate(id: number): Observable<void> {
    return this.http.patch<void>(`${this.url}/${id}/activar`, null);
  }

  deactivate(id: number): Observable<void> {
    return this.http.patch<void>(`${this.url}/${id}/desactivar`, null);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
