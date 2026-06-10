import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../../../core/config/api.config';
import {
  Carrito,
  CarritoCantidadRequest,
  CarritoItemRequest,
  CarritoLinea,
} from '../models/carrito.model';

@Injectable({ providedIn: 'root' })
export class CarritoService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_BASE_URL}/carrito`;

  getMiCarrito(): Observable<Carrito> {
    return this.http.get<Carrito>(this.url);
  }

  agregar(body: CarritoItemRequest): Observable<CarritoLinea> {
    return this.http.post<CarritoLinea>(`${this.url}/items`, body);
  }

  actualizarCantidad(itemId: number, body: CarritoCantidadRequest): Observable<CarritoLinea> {
    return this.http.patch<CarritoLinea>(`${this.url}/items/${itemId}`, body);
  }

  eliminar(itemId: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/items/${itemId}`);
  }

  vaciar(): Observable<void> {
    return this.http.delete<void>(this.url);
  }
}