import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { CarritoService } from '../../service/carrito.service';
import { PedidoService } from '../../service/pedido.service';
import { CarritoLinea } from '../../models/carrito.model';
import { mensajeErrorApi } from '../../../../core/utils/api-error';

@Component({
  selector: 'app-carrito',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './carrito.html',
})
export class CarritoComponent implements OnInit {
  private readonly carritoService = inject(CarritoService);
  private readonly pedidoService = inject(PedidoService);
  private readonly router = inject(Router);

  items = signal<CarritoLinea[]>([]);
  totalItems = signal(0);
  total = signal(0);
  cargando = signal(true);
  guardando = signal(false);
  error = signal<string | null>(null);
  exito = signal<string | null>(null);

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando.set(true);
    this.error.set(null);
    this.carritoService.getMiCarrito().subscribe({
      next: (carrito) => {
        this.items.set(carrito.items ?? []);
        this.totalItems.set(carrito.totalItems);
        this.total.set(Number(carrito.total));
        this.cargando.set(false);
      },
      error: (err) => {
        this.cargando.set(false);
        this.error.set(mensajeErrorApi(err, 'No se pudo cargar el carrito.'));
      },
    });
  }

  cambiarCantidad(linea: CarritoLinea, delta: number): void {
    const nueva = linea.cantidad + delta;
    if (nueva < 1 || nueva > linea.stockDisponible) {
      return;
    }
    this.guardando.set(true);
    this.exito.set(null);
    this.carritoService.actualizarCantidad(linea.id, { cantidad: nueva }).subscribe({
      next: () => {
        this.guardando.set(false);
        this.cargar();
      },
      error: (err) => {
        this.guardando.set(false);
        this.error.set(mensajeErrorApi(err, 'No se pudo actualizar la cantidad.'));
      },
    });
  }

  eliminar(linea: CarritoLinea): void {
    if (!confirm(`¿Quitar "${linea.productoNombre}" del carrito?`)) {
      return;
    }
    this.guardando.set(true);
    this.carritoService.eliminar(linea.id).subscribe({
      next: () => {
        this.guardando.set(false);
        this.exito.set('Producto eliminado del carrito.');
        this.cargar();
      },
      error: (err) => {
        this.guardando.set(false);
        this.error.set(mensajeErrorApi(err, 'No se pudo eliminar.'));
      },
    });
  }

  vaciar(): void {
    if (!confirm('¿Vaciar todo el carrito?')) {
      return;
    }
    this.guardando.set(true);
    this.carritoService.vaciar().subscribe({
      next: () => {
        this.guardando.set(false);
        this.exito.set('Carrito vacío.');
        this.cargar();
      },
      error: (err) => {
        this.guardando.set(false);
        this.error.set(mensajeErrorApi(err, 'No se pudo vaciar el carrito.'));
      },
    });
  }

  confirmarPedido(): void {
    if (this.items().length === 0) {
      this.error.set('El carrito está vacío. Agrega productos desde la tienda.');
      return;
    }
    if (!confirm('¿Confirmar pedido? Se descontará el stock y se vaciará tu carrito.')) {
      return;
    }
    this.guardando.set(true);
    this.error.set(null);
    this.exito.set(null);
    this.pedidoService.crearDesdeCarrito().subscribe({
      next: (pedido) => {
        this.guardando.set(false);
        this.exito.set(`Pedido #${pedido.id} confirmado.`);
        this.router.navigate(['/mis-pedidos']);
      },
      error: (err) => {
        this.guardando.set(false);
        this.error.set(mensajeErrorApi(err, 'No se pudo confirmar el pedido.'));
      },
    });
  }

  formatearPrecio(valor: number): string {
    return new Intl.NumberFormat('es-MX', { style: 'currency', currency: 'MXN' }).format(valor);
  }
}