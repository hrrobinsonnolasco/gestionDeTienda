import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../service/auth.service';
import { mensajeErrorApi } from '../../../../core/utils/api-error';

type AuthMode = 'login' | 'register';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './login.html',
})
export class LoginComponent {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);

  modo = signal<AuthMode>('login');
  cargando = signal(false);
  error = signal<string | null>(null);
  exito = signal<string | null>(null);

  loginForm = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6)]],
    remember: [true],
  });

  registerForm = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6), Validators.maxLength(100)]],
    confirmPassword: ['', [Validators.required]],
  });

  cambiarModo(modo: AuthMode): void {
    this.modo.set(modo);
    this.error.set(null);
    this.exito.set(null);
  }

  enviarLogin(): void {
    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }

    const v = this.loginForm.getRawValue();
    this.cargando.set(true);
    this.error.set(null);
    this.exito.set(null);

    this.authService.login({ email: v.email.trim(), password: v.password }, v.remember).subscribe({
      next: () => {
        this.cargando.set(false);
        this.router.navigate([this.authService.getHomeRoute()]);
      },
      error: (err) => {
        this.cargando.set(false);
        this.error.set(mensajeErrorApi(err, 'No se pudo iniciar sesión.'));
        console.error(err);
      },
    });
  }

  enviarRegister(): void {
    if (this.registerForm.invalid) {
      this.registerForm.markAllAsTouched();
      return;
    }

    const v = this.registerForm.getRawValue();
    if (v.password !== v.confirmPassword) {
      this.error.set('Las contraseñas no coinciden.');
      return;
    }

    this.cargando.set(true);
    this.error.set(null);
    this.exito.set(null);

    this.authService
      .register({
        nombre: v.nombre.trim(),
        email: v.email.trim(),
        password: v.password,
      })
      .subscribe({
        next: () => {
          this.cargando.set(false);
          this.exito.set('Cuenta creada. Ahora puedes iniciar sesión.');
          this.loginForm.patchValue({ email: v.email.trim(), password: '' });
          this.modo.set('login');
        },
        error: (err) => {
          this.cargando.set(false);
          this.error.set(mensajeErrorApi(err, 'No se pudo registrar la cuenta.'));
          console.error(err);
        },
      });
  }

  loginCampoInvalido(campo: 'email' | 'password'): boolean {
    const c = this.loginForm.get(campo);
    return !!c && c.invalid && c.touched;
  }

  registerCampoInvalido(
    campo: 'nombre' | 'email' | 'password' | 'confirmPassword',
  ): boolean {
    const c = this.registerForm.get(campo);
    return !!c && c.invalid && c.touched;
  }
}
