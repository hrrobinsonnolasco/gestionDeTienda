import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { forkJoin } from 'rxjs';
import { ProductoService } from '../../service/producto.service';
import { CategoriaService } from '../../service/categoria.service';
import { Producto } from '../../models/producto.model';
import { Categoria } from '../../models/categoria.model';
import { mensajeErrorApi } from '../../../../core/utils/api-error';
import { CarritoService } from '../../service/carrito.service';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-tienda',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './tienda.html',
})
export class TiendaComponent implements OnInit {
  private readonly productoService = inject(ProductoService);
  private readonly categoriaService = inject(CategoriaService);
  private readonly carritoService = inject(CarritoService);

  exito = signal<string | null>(null);
  productos = signal<Producto[]>([]);
  categorias = signal<Categoria[]>([]);
  categoriaSeleccionada = signal<number | null>(null);
  cargando = signal(true);
  error = signal<string | null>(null);

  productosVisibles = computed(() => {
    const lista = this.productos().filter((p) => p.activo);
    const catId = this.categoriaSeleccionada();
    if (catId == null) {
      return lista;
    }
    return lista.filter((p) => p.categoriaId === catId);
  });

  ngOnInit(): void {
    forkJoin({
      productos: this.productoService.getAll(),
      categorias: this.categoriaService.getAll(),
    }).subscribe({
      next: ({ productos, categorias }) => {
        this.productos.set(productos);
        this.categorias.set(categorias.filter((c) => c.activo));
        this.cargando.set(false);
      },
      error: (err) => {
        this.cargando.set(false);
        this.error.set(mensajeErrorApi(err, 'No se pudo cargar la tienda.'));
      },
    });
  }

  filtrarCategoria(id: number | null): void {
    this.categoriaSeleccionada.set(id);
  }

  agregarAlCarrito(producto: Producto): void {
    if (producto.stock <= 0) {
      return;
    }
    this.error.set(null);
    this.exito.set(null);
    this.carritoService
      .agregar({ productoId: producto.id, cantidad: 1 })
      .subscribe({
        next: () => {
          this.exito.set(`"${producto.nombre}" se agregó al carrito.`);
        },
        error: (err) => {
          this.error.set(mensajeErrorApi(err, 'No se pudo agregar al carrito.'));
        },
      });
  }

  formatearPrecio(precio: number): string {
    return new Intl.NumberFormat('es-MX', {
      style: 'currency',
      currency: 'MXN',
    }).format(precio);
  }
}