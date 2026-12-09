import { Routes } from '@angular/router';
import { authGuard, adminGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  { path: 'login', loadComponent: () => import('./features/auth/login.component').then(m => m.LoginComponent) },
  { path: 'dashboard', canActivate: [authGuard], loadComponent: () => import('./features/dashboard/dashboard.component').then(m => m.DashboardComponent) },
  { path: 'productos', canActivate: [authGuard], loadComponent: () => import('./features/placeholder/placeholder.component').then(m => m.PlaceholderComponent), data: { title: 'Productos', description: 'Catálogo, búsqueda y administración de productos.', icon: '▣' } },
  { path: 'inventario', canActivate: [adminGuard], loadComponent: () => import('./features/placeholder/placeholder.component').then(m => m.PlaceholderComponent), data: { title: 'Inventario', description: 'Existencias, ajustes y movimientos de inventario.', icon: '▤' } },
  { path: 'pedidos', canActivate: [authGuard], loadComponent: () => import('./features/placeholder/placeholder.component').then(m => m.PlaceholderComponent), data: { title: 'Pedidos', description: 'Consulta y seguimiento de pedidos y descuentos.', icon: '▧' } },
  { path: 'usuarios', canActivate: [adminGuard], loadComponent: () => import('./features/placeholder/placeholder.component').then(m => m.PlaceholderComponent), data: { title: 'Usuarios', description: 'Administración de usuarios y asignación de roles.', icon: '♙' } },
  { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
  { path: '**', redirectTo: 'dashboard' }
];
