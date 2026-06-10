import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { AuthService } from '../../../iam/service/auth.service';
import { CategoriaService } from '../../service/categoria.service';
import { ProductoService } from '../../service/producto.service';
import { Categoria } from '../../models/categoria.model';
import { Producto } from '../../models/producto.model';
import { CategoriaRequest } from '../../models/categoria-request.model';
import { ProductoRequest } from '../../models/producto-request.model';
import { mensajeErrorApi } from '../../../../core/utils/api-error';

type ModalTipo = 'categoria' | 'producto' | null;

@Component({
  selector: 'app-gestion-products',
  standalone: true,
  imports: [CommonModule, RouterLink, ReactiveFormsModule],
  templateUrl: './gestion-products.html',
  styleUrl: './gestion-products.css',
})
export class GestionProducts implements OnInit {
  private readonly categoriaService = inject(CategoriaService);
  private readonly productoService = inject(ProductoService);
  private readonly fb = inject(FormBuilder);
  protected readonly authService = inject(AuthService);

  categorias = signal<Categoria[]>([]);
  productos = signal<Producto[]>([]);
  cargando = signal(true);
  error = signal<string | null>(null);
  exito = signal<string | null>(null);
  guardando = signal(false);
  modalTipo = signal<ModalTipo>(null);
  editandoCategoriaId = signal<number | null>(null);
  editandoProductoId = signal<number | null>(null);
  soloLectura = signal(false);

  categoriaForm = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(100)]],
    descripcion: [''],
    activo: [true],
  });

  productoForm = this.fb.nonNullable.group({
    categoriaId: [0, [Validators.required, Validators.min(1)]],
    nombre: ['', [Validators.required, Validators.maxLength(150)]],
    descripcion: [''],
    precio: [0, [Validators.required, Validators.min(0.01)]],
    stock: [0, [Validators.required, Validators.min(0)]],
    sku: [''],
    imagenUrl: [''],
    activo: [true],
  });

  ngOnInit(): void {
    this.soloLectura.set(!this.authService.canManage());
    this.cargarCatalogo();
  }

  cargarCatalogo(): void {
    this.cargando.set(true);
    this.error.set(null);
    forkJoin({
      categorias: this.categoriaService.getAll(),
      productos: this.productoService.getAll(),
    }).subscribe({
      next: ({ categorias, productos }) => {
        this.categorias.set(categorias);
        this.productos.set(productos);
        this.cargando.set(false);
      },
      error: (err) => {
        this.error.set(
          mensajeErrorApi(err, 'No se pudieron cargar categorías ni productos. ¿API y CORS activos?'),
        );
        this.cargando.set(false);
        console.error(err);
      },
    });
  }

  abrirCrearCategoria(): void {
    if (this.soloLectura()) {
      this.error.set('No tienes permisos para crear categorías.');
      return;
    }
    this.editandoCategoriaId.set(null);
    this.categoriaForm.reset({ nombre: '', descripcion: '', activo: true });
    this.modalTipo.set('categoria');
  }

  abrirEditarCategoria(c: Categoria): void {
    if (this.soloLectura()) {
      this.error.set('No tienes permisos para editar categorías.');
      return;
    }
    this.editandoCategoriaId.set(c.id);
    this.categoriaForm.setValue({
      nombre: c.nombre,
      descripcion: c.descripcion ?? '',
      activo: c.activo,
    });
    this.modalTipo.set('categoria');
  }

  abrirCrearProducto(): void {
    if (this.soloLectura()) {
      this.error.set('No tienes permisos para crear productos.');
      return;
    }
    this.editandoProductoId.set(null);
    const primeraCat = this.categorias()[0]?.id ?? 0;
    this.productoForm.reset({
      categoriaId: primeraCat,
      nombre: '',
      descripcion: '',
      precio: 0,
      stock: 0,
      sku: '',
      imagenUrl: '',
      activo: true,
    });
    this.modalTipo.set('producto');
  }

  abrirEditarProducto(p: Producto): void {
    if (this.soloLectura()) {
      this.error.set('No tienes permisos para editar productos.');
      return;
    }
    this.editandoProductoId.set(p.id);
    this.productoForm.setValue({
      categoriaId: p.categoriaId,
      nombre: p.nombre,
      descripcion: p.descripcion ?? '',
      precio: p.precio,
      stock: p.stock,
      sku: p.sku ?? '',
      imagenUrl: p.imagenUrl ?? '',
      activo: p.activo,
    });
    this.modalTipo.set('producto');
  }

  cerrarModal(): void {
    this.modalTipo.set(null);
    this.editandoCategoriaId.set(null);
    this.editandoProductoId.set(null);
  }

  guardarCategoria(): void {
    if (this.soloLectura()) {
      this.error.set('No tienes permisos para guardar categorías.');
      return;
    }
    if (this.categoriaForm.invalid) {
      this.categoriaForm.markAllAsTouched();
      return;
    }
    const v = this.categoriaForm.getRawValue();
    const body: CategoriaRequest = {
      nombre: v.nombre.trim(),
      descripcion: v.descripcion.trim() || null,
      activo: v.activo,
    };

    this.guardando.set(true);
    this.exito.set(null);
    this.error.set(null);

    const id = this.editandoCategoriaId();
    const req = id
      ? this.categoriaService.update(id, body)
      : this.categoriaService.create(body);

    req.subscribe({
      next: () => {
        this.guardando.set(false);
        this.cerrarModal();
        this.exito.set(id ? 'Categoría actualizada.' : 'Categoría creada.');
        this.cargarCatalogo();
      },
      error: (err) => {
        this.guardando.set(false);
        this.error.set(mensajeErrorApi(err, 'No se pudo guardar la categoría.'));
        console.error(err);
      },
    });
  }

  guardarProducto(): void {
    if (this.soloLectura()) {
      this.error.set('No tienes permisos para guardar productos.');
      return;
    }
    if (this.productoForm.invalid) {
      this.productoForm.markAllAsTouched();
      return;
    }
    const v = this.productoForm.getRawValue();
    const body: ProductoRequest = {
      categoriaId: v.categoriaId,
      nombre: v.nombre.trim(),
      descripcion: v.descripcion.trim() || null,
      precio: v.precio,
      stock: v.stock,
      sku: v.sku.trim() || null,
      imagenUrl: v.imagenUrl.trim() || null,
      activo: v.activo,
    };

    this.guardando.set(true);
    this.exito.set(null);
    this.error.set(null);

    const id = this.editandoProductoId();
    const req = id
      ? this.productoService.update(id, body)
      : this.productoService.create(body);

    req.subscribe({
      next: () => {
        this.guardando.set(false);
        this.cerrarModal();
        this.exito.set(id ? 'Producto actualizado.' : 'Producto creado.');
        this.cargarCatalogo();
      },
      error: (err) => {
        this.guardando.set(false);
        this.error.set(mensajeErrorApi(err, 'No se pudo guardar el producto.'));
        console.error(err);
      },
    });
  }

  alternarCategoria(c: Categoria): void {
    if (this.soloLectura()) {
      this.error.set('No tienes permisos para cambiar el estado.');
      return;
    }
    const accion = c.activo
      ? this.categoriaService.deactivate(c.id)
      : this.categoriaService.activate(c.id);
    accion.subscribe({
      next: () => {
        this.exito.set(c.activo ? 'Categoría desactivada.' : 'Categoría activada.');
        this.cargarCatalogo();
      },
      error: (err) => {
        this.error.set(mensajeErrorApi(err, 'No se pudo cambiar el estado.'));
      },
    });
  }

  alternarProducto(p: Producto): void {
    if (this.soloLectura()) {
      this.error.set('No tienes permisos para cambiar el estado.');
      return;
    }
    const accion = p.activo
      ? this.productoService.deactivate(p.id)
      : this.productoService.activate(p.id);
    accion.subscribe({
      next: () => {
        this.exito.set(p.activo ? 'Producto desactivado.' : 'Producto activado.');
        this.cargarCatalogo();
      },
      error: (err) => {
        this.error.set(mensajeErrorApi(err, 'No se pudo cambiar el estado.'));
      },
    });
  }

  eliminarCategoria(c: Categoria): void {
    if (this.soloLectura()) {
      this.error.set('No tienes permisos para eliminar categorías.');
      return;
    }
    if (!confirm(`¿Eliminar permanentemente la categoría "${c.nombre}"?`)) {
      return;
    }
    this.categoriaService.delete(c.id).subscribe({
      next: () => {
        this.exito.set('Categoría eliminada.');
        this.cargarCatalogo();
      },
      error: (err) => {
        this.error.set(mensajeErrorApi(err, 'No se pudo eliminar la categoría.'));
      },
    });
  }

  eliminarProducto(p: Producto): void {
    if (this.soloLectura()) {
      this.error.set('No tienes permisos para eliminar productos.');
      return;
    }
    if (!confirm(`¿Eliminar permanentemente el producto "${p.nombre}"?`)) {
      return;
    }
    this.productoService.delete(p.id).subscribe({
      next: () => {
        this.exito.set('Producto eliminado.');
        this.cargarCatalogo();
      },
      error: (err) => {
        this.error.set(mensajeErrorApi(err, 'No se pudo eliminar el producto.'));
      },
    });
  }

  categoriaCampoInvalido(campo: 'nombre' | 'descripcion' | 'activo'): boolean {
    const c = this.categoriaForm.get(campo);
    return !!c && c.invalid && c.touched;
  }

  productoCampoInvalido(
    campo: 'categoriaId' | 'nombre' | 'descripcion' | 'precio' | 'stock' | 'sku' | 'imagenUrl' | 'activo',
  ): boolean {
    const c = this.productoForm.get(campo);
    return !!c && c.invalid && c.touched;
  }
}
