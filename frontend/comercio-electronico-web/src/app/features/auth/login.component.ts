import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { finalize } from 'rxjs';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule],
  template: `
    <main class="login-page">
      <section class="login-showcase">
        <div class="showcase-brand"><span class="brand-mark">C</span><span>Comercio<span class="brand-light">Pro</span></span></div>
        <div class="showcase-copy">
          <span class="eyebrow">PLATAFORMA DE GESTIÓN COMERCIAL</span>
          <h1>Todo tu negocio,<br><em>en un solo lugar.</em></h1>
          <p>Administra productos, inventario, pedidos y clientes desde una experiencia simple y segura.</p>
          <div class="showcase-points"><span>✓ Control centralizado</span><span>✓ Inventario actualizado</span><span>✓ Pedidos bajo control</span></div>
        </div>
        <div class="showcase-footer">GESTIÓN INTELIGENTE · COMERCIO ELECTRÓNICO</div>
      </section>
      <section class="login-panel">
        <div class="login-card">
          <div class="mobile-brand"><span class="brand-mark">C</span><strong>ComercioPro</strong></div>
          <div class="login-heading"><span class="eyebrow">BIENVENIDO DE NUEVO</span><h2>Iniciar sesión</h2><p>Ingresa tus credenciales para continuar.</p></div>
          <form [formGroup]="form" (ngSubmit)="submit()" novalidate>
            <label for="email">Correo electrónico</label>
            <div class="input-wrap"><span class="field-icon">✉</span><input id="email" type="email" formControlName="correoElectronico" placeholder="nombre@empresa.com" autocomplete="username"></div>
            @if (form.controls.correoElectronico.touched && form.controls.correoElectronico.invalid) { <small class="field-error">Ingresa un correo electrónico válido.</small> }
            <label for="password">Contraseña</label>
            <div class="input-wrap"><span class="field-icon">⌑</span><input id="password" [type]="showPassword() ? 'text' : 'password'" formControlName="contrasena" placeholder="Tu contraseña" autocomplete="current-password"><button class="password-toggle" type="button" (click)="showPassword.set(!showPassword())">{{ showPassword() ? 'Ocultar' : 'Ver' }}</button></div>
            @if (form.controls.contrasena.touched && form.controls.contrasena.invalid) { <small class="field-error">La contraseña es obligatoria.</small> }
            @if (error()) { <div class="login-error" role="alert">{{ error() }}</div> }
            <button class="submit-button" type="submit" [disabled]="loading()">{{ loading() ? 'Ingresando…' : 'Ingresar a mi cuenta' }} <span>→</span></button>
          </form>
          <div class="login-security"><span>▣</span> Conexión protegida mediante autenticación segura.</div>
        </div>
        <footer class="login-copyright">© 2026 ComercioPro. Todos los derechos reservados.</footer>
      </section>
    </main>
  `
})
export class LoginComponent {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  readonly loading = signal(false);
  readonly error = signal('');
  readonly showPassword = signal(false);
  readonly form = this.fb.nonNullable.group({
    correoElectronico: ['', [Validators.required, Validators.email]],
    contrasena: ['', Validators.required]
  });

  submit(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid || this.loading()) return;
    this.loading.set(true);
    this.error.set('');
    this.auth.login(this.form.getRawValue()).pipe(finalize(() => this.loading.set(false))).subscribe({
      next: () => void this.router.navigate(['/dashboard']),
      error: error => this.error.set(this.errorMessage(error))
    });
  }

  private errorMessage(error: { status?: number; error?: { message?: string; detail?: string } }): string {
    if (error.status === 0) return 'No fue posible conectar con el servidor. Verifica que el backend esté iniciado.';
    if (error.status === 401) return 'Correo o contraseña incorrectos.';
    return error.error?.detail ?? error.error?.message ?? 'No fue posible iniciar sesión. Inténtalo nuevamente.';
  }
}
