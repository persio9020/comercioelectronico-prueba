import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './dashboard.component.html',
})
export class DashboardComponent {
  readonly auth = inject(AuthService);
  get firstName(): string {
    return this.auth.session()?.nombre?.split(' ')[0] ?? 'bienvenido';
  }
  get initials(): string {
    return (this.auth.session()?.nombre ?? 'U')
      .split(' ')
      .slice(0, 2)
      .map((part) => part[0])
      .join('')
      .toUpperCase();
  }
  get roleLabel(): string {
    return this.auth.isAdministrator() ? 'Administrador' : 'Cliente';
  }
  logout(): void {
    this.auth.logout();
    location.assign('/login');
  }
}
