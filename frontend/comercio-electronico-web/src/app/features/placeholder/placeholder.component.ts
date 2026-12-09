import { Component, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({ selector: 'app-placeholder', standalone: true, imports: [RouterLink], template: `
  <div class="app-shell"><aside class="sidebar"><a class="sidebar-brand" routerLink="/dashboard"><span class="brand-mark">C</span><span>Comercio<span class="brand-light">Pro</span></span></a><div class="nav-caption">MENÚ PRINCIPAL</div><nav class="main-nav"><a class="nav-link" routerLink="/dashboard"><span>▦</span> Resumen</a><a class="nav-link" routerLink="/productos"><span>▣</span> Productos</a><a class="nav-link" routerLink="/inventario"><span>▤</span> Inventario</a><a class="nav-link" routerLink="/pedidos"><span>▧</span> Pedidos</a>@if (auth.isAdministrator()) { <a class="nav-link" routerLink="/usuarios"><span>♙</span> Usuarios</a> }</nav><div class="sidebar-bottom"><button class="logout-button" (click)="logout()">↪ &nbsp; Cerrar sesión</button></div></aside><main class="workspace"><header class="topbar"><div class="breadcrumb"><a routerLink="/dashboard">Principal</a> <span>/</span> <strong>{{ title }}</strong></div><div class="topbar-user"><div class="avatar">{{ initials }}</div><div><strong>{{ auth.session()?.nombre }}</strong><small>{{ auth.isAdministrator() ? 'Administrador' : 'Cliente' }}</small></div></div></header><section class="page-content"><span class="eyebrow">MÓDULO</span><h1>{{ title }}</h1><p class="module-description">{{ description }}</p><div class="module-coming"><span>{{ icon }}</span><h2>Estamos preparando este módulo</h2><p>La estructura de navegación y los permisos ya están configurados. En la siguiente entrega conectaremos esta pantalla con los servicios reales del backend.</p><a routerLink="/dashboard">Volver al resumen →</a></div></section></main></div>
` })
export class PlaceholderComponent {
  private readonly route = inject(ActivatedRoute);
  readonly auth = inject(AuthService);
  get title(): string { return this.route.snapshot.data['title'] as string ?? 'Módulo'; }
  get description(): string { return this.route.snapshot.data['description'] as string ?? ''; }
  get icon(): string { return this.route.snapshot.data['icon'] as string ?? '◈'; }
  get initials(): string { return (this.auth.session()?.nombre ?? 'U').split(' ').slice(0, 2).map(part => part[0]).join('').toUpperCase(); }
  logout(): void { this.auth.logout(); location.assign('/login'); }
}
