import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../../../core/config/api.config';
import { Categoria } from '../models/categoria.model';
import { CategoriaRequest } from '../models/categoria-request.model';

@Injectable({ providedIn: 'root' })
export class CategoriaService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_BASE_URL}/categorias`;

  getAll(): Observable<Categoria[]> {
    return this.http.get<Categoria[]>(this.url);
  }

  getById(id: number): Observable<Categoria> {
    return this.http.get<Categoria>(`${this.url}/${id}`);
  }

  create(body: CategoriaRequest): Observable<Categoria> {
    return this.http.post<Categoria>(this.url, body);
  }

  update(id: number, body: CategoriaRequest): Observable<Categoria> {
    return this.http.put<Categoria>(`${this.url}/${id}`, body);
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
