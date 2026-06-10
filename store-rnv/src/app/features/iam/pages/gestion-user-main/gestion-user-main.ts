import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { UsuarioService } from '../../service/usuario.service';
import { AuthService } from '../../service/auth.service';
import { Usuario } from '../../models/usuario.model';
import { UsuarioRequest } from '../../models/usuario-request.model';
import { mensajeErrorApi } from '../../../../core/utils/api-error';

@Component({
  selector: 'app-usuario-lista',
  standalone: true,
  imports: [CommonModule, RouterLink, ReactiveFormsModule],
  templateUrl: './gestion-user-main.html',
})
export class UsuarioListaComponent implements OnInit {
  private readonly usuarioService = inject(UsuarioService);
  private readonly authService = inject(AuthService);
  private readonly fb = inject(FormBuilder);

  usuarios = signal<Usuario[]>([]);
  cargando = signal(true);
  error = signal<string | null>(null);
  exito = signal<string | null>(null);
  guardando = signal(false);
  modalAbierto = signal(false);
  editandoId = signal<number | null>(null);
  soloLectura = signal(false);

  form = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email]],
    telefono: [''],
    direccion: [''],
    activo: [true],
  });

  ngOnInit(): void {
    this.soloLectura.set(!this.authService.canManage());
    this.cargarUsuarios();
  }

  cargarUsuarios(): void {
    this.cargando.set(true);
    this.error.set(null);
    this.usuarioService.getAll().subscribe({
      next: (data) => {
        this.usuarios.set(data);
        this.cargando.set(false);
      },
      error: (err) => {
        this.error.set(mensajeErrorApi(err, 'No se pudo cargar usuarios. ¿API y CORS activos?'));
        this.cargando.set(false);
        console.error(err);
      },
    });
  }

  abrirCrear(): void {
    if (this.soloLectura()) {
      this.error.set('No tienes permisos para crear usuarios.');
      return;
    }
    this.editandoId.set(null);
    this.form.reset({ nombre: '', email: '', telefono: '', direccion: '', activo: true });
    this.modalAbierto.set(true);
  }

  abrirEditar(usuario: Usuario): void {
    if (this.soloLectura()) {
      this.error.set('No tienes permisos para editar usuarios.');
      return;
    }
    this.editandoId.set(usuario.id);
    this.form.setValue({
      nombre: usuario.nombre,
      email: usuario.email,
      telefono: usuario.telefono ?? '',
      direccion: usuario.direccion ?? '',
      activo: usuario.activo,
    });
    this.modalAbierto.set(true);
  }

  cerrarModal(): void {
    this.modalAbierto.set(false);
    this.editandoId.set(null);
  }

  guardar(): void {
    if (this.soloLectura()) {
      this.error.set('No tienes permisos para guardar cambios.');
      return;
    }
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const body: UsuarioRequest = {
      nombre: v.nombre.trim(),
      email: v.email.trim(),
      telefono: v.telefono.trim() || null,
      direccion: v.direccion.trim() || null,
      activo: v.activo,
    };

    this.guardando.set(true);
    this.exito.set(null);
    this.error.set(null);

    const id = this.editandoId();
    const req = id
      ? this.usuarioService.update(id, body)
      : this.usuarioService.create(body);

    req.subscribe({
      next: () => {
        this.guardando.set(false);
        this.cerrarModal();
        this.exito.set(id ? 'Usuario actualizado correctamente.' : 'Usuario creado correctamente.');
        this.cargarUsuarios();
      },
      error: (err) => {
        this.guardando.set(false);
        this.error.set(mensajeErrorApi(err, 'No se pudo guardar el usuario.'));
        console.error(err);
      },
    });
  }

  alternarActivo(usuario: Usuario): void {
    if (this.soloLectura()) {
      this.error.set('No tienes permisos para cambiar el estado.');
      return;
    }
    const accion = usuario.activo
      ? this.usuarioService.deactivate(usuario.id)
      : this.usuarioService.activate(usuario.id);
    accion.subscribe({
      next: () => {
        this.exito.set(usuario.activo ? 'Usuario desactivado.' : 'Usuario activado.');
        this.cargarUsuarios();
      },
      error: (err) => {
        this.error.set(mensajeErrorApi(err, 'No se pudo cambiar el estado.'));
        console.error(err);
      },
    });
  }

  eliminar(usuario: Usuario): void {
    if (this.soloLectura()) {
      this.error.set('No tienes permisos para eliminar usuarios.');
      return;
    }
    if (!confirm(`¿Eliminar permanentemente a "${usuario.nombre}"?`)) {
      return;
    }
    this.usuarioService.delete(usuario.id).subscribe({
      next: () => {
        this.exito.set('Usuario eliminado.');
        this.cargarUsuarios();
      },
      error: (err) => {
        this.error.set(mensajeErrorApi(err, 'No se pudo eliminar el usuario.'));
        console.error(err);
      },
    });
  }

  campoInvalido(campo: string): boolean {
    const c = this.form.get(campo);
    return !!c && c.invalid && c.touched;
  }
}
