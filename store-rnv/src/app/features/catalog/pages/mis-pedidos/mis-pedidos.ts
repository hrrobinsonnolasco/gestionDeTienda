import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { PedidoService } from '../../service/pedido.service';
import { Pedido } from '../../models/pedido.model';
import { mensajeErrorApi } from '../../../../core/utils/api-error';

@Component({
  selector: 'app-mis-pedidos',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './mis-pedidos.html',
})
export class MisPedidosComponent implements OnInit {
  private readonly pedidoService = inject(PedidoService);

  pedidos = signal<Pedido[]>([]);
  pedidoDetalle = signal<Pedido | null>(null);
  cargando = signal(true);
  cargandoDetalle = signal(false);
  error = signal<string | null>(null);

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando.set(true);
    this.error.set(null);
    this.pedidoService.misPedidos().subscribe({
      next: (data) => {
        this.pedidos.set(data);
        this.cargando.set(false);
      },
      error: (err) => {
        this.cargando.set(false);
        this.error.set(mensajeErrorApi(err, 'No se pudieron cargar tus pedidos.'));
      },
    });
  }

  verDetalle(pedido: Pedido): void {
    if (this.pedidoDetalle()?.id === pedido.id) {
      this.pedidoDetalle.set(null);
      return;
    }
    this.cargandoDetalle.set(true);
    this.pedidoService.getById(pedido.id).subscribe({
      next: (detalle) => {
        this.pedidoDetalle.set(detalle);
        this.cargandoDetalle.set(false);
      },
      error: (err) => {
        this.cargandoDetalle.set(false);
        this.error.set(mensajeErrorApi(err, 'No se pudo cargar el detalle del pedido.'));
      },
    });
  }

  formatearPrecio(valor: number): string {
    return new Intl.NumberFormat('es-MX', { style: 'currency', currency: 'MXN' }).format(valor);
  }

  formatearFecha(iso: string): string {
    return new Date(iso).toLocaleString('es-MX', {
      dateStyle: 'medium',
      timeStyle: 'short',
    });
  }

  etiquetaEstado(estado: string): string {
    const map: Record<string, string> = {
      PENDIENTE: 'Pendiente',
      CONFIRMADO: 'Confirmado',
      ENVIADO: 'Enviado',
      ENTREGADO: 'Entregado',
      CANCELADO: 'Cancelado',
    };
    return map[estado] ?? estado;
  }

  claseEstado(estado: string): string {
    const map: Record<string, string> = {
      PENDIENTE: 'bg-amber-100 text-amber-800',
      CONFIRMADO: 'bg-emerald-100 text-emerald-800',
      ENVIADO: 'bg-sky-100 text-sky-800',
      ENTREGADO: 'bg-indigo-100 text-indigo-800',
      CANCELADO: 'bg-red-100 text-red-800',
    };
    return map[estado] ?? 'bg-slate-100 text-slate-700';
  }
}
