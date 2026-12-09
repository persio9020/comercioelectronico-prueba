import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-dashboard', standalone: true, imports: [RouterLink],
  template: `
    <div class="app-shell">
      <aside class="sidebar">
        <a class="sidebar-brand" routerLink="/dashboard"><span class="brand-mark">C</span><span>Comercio<span class="brand-light">Pro</span></span></a>
        <div class="nav-caption">MENÚ PRINCIPAL</div>
        <nav class="main-nav">
          <a class="nav-link active" routerLink="/dashboard"><span>▦</span> Resumen</a>
          <a class="nav-link" routerLink="/productos"><span>▣</span> Productos</a>
          <a class="nav-link" routerLink="/inventario"><span>▤</span> Inventario</a>
          <a class="nav-link" routerLink="/pedidos"><span>▧</span> Pedidos</a>
          @if (auth.isAdministrator()) { <a class="nav-link" routerLink="/usuarios"><span>♙</span> Usuarios</a> }
        </nav>
        <div class="sidebar-bottom"><div class="help-card"><span class="help-icon">?</span><strong>¿Necesitas ayuda?</strong><p>Consulta la documentación de la plataforma.</p></div><button class="logout-button" (click)="logout()"><span>↪</span> Cerrar sesión</button></div>
      </aside>
      <main class="workspace">
        <header class="topbar"><div class="breadcrumb">Principal <span>/</span> <strong>Resumen</strong></div><div class="topbar-user"><div class="avatar">{{ initials }}</div><div><strong>{{ auth.session()?.nombre }}</strong><small>{{ roleLabel }}</small></div><button class="top-logout" aria-label="Cerrar sesión" (click)="logout()">⌄</button></div></header>
        <section class="page-content">
          <div class="welcome-row"><div><span class="eyebrow">PANEL DE CONTROL</span><h1>¡Hola, {{ firstName }}! <span>👋</span></h1><p>Este es el resumen de tu operación comercial.</p></div><div class="today-chip">◷ &nbsp; Vista general</div></div>
          <div class="notice-card"><div class="notice-icon">✦</div><div><strong>Tu espacio de trabajo está listo</strong><p>Estamos preparando los indicadores y módulos para que puedas gestionar tu operación desde aquí.</p></div></div>
          <h2 class="section-title">Accesos rápidos</h2>
          <div class="quick-grid">
            <a class="quick-card" routerLink="/productos"><span class="quick-icon blue">▣</span><strong>Productos</strong><p>Consulta y administra el catálogo.</p><span class="quick-arrow">→</span></a>
            <a class="quick-card" routerLink="/inventario"><span class="quick-icon mint">▤</span><strong>Inventario</strong><p>Revisa existencias y movimientos.</p><span class="quick-arrow">→</span></a>
            <a class="quick-card" routerLink="/pedidos"><span class="quick-icon violet">▧</span><strong>Pedidos</strong><p>Gestiona el ciclo de tus pedidos.</p><span class="quick-arrow">→</span></a>
            @if (auth.isAdministrator()) { <a class="quick-card" routerLink="/usuarios"><span class="quick-icon amber">♙</span><strong>Usuarios</strong><p>Administra cuentas y permisos.</p><span class="quick-arrow">→</span></a> }
          </div>
          <div class="dashboard-footnote">ComercioPro <span>·</span> Gestión comercial sencilla y segura.</div>
        </section>
      </main>
    </div>
  `
})
export class DashboardComponent {
  readonly auth = inject(AuthService);
  get firstName(): string { return this.auth.session()?.nombre?.split(' ')[0] ?? 'bienvenido'; }
  get initials(): string { return (this.auth.session()?.nombre ?? 'U').split(' ').slice(0, 2).map(part => part[0]).join('').toUpperCase(); }
  get roleLabel(): string { return this.auth.isAdministrator() ? 'Administrador' : 'Cliente'; }
  logout(): void { this.auth.logout(); location.assign('/login'); }
}
