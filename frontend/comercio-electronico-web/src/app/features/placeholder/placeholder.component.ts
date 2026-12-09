import { Component, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-placeholder',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './placeholder.component.html',
})
export class PlaceholderComponent {
  private readonly route = inject(ActivatedRoute);
  readonly auth = inject(AuthService);
  get title(): string {
    return (this.route.snapshot.data['title'] as string) ?? 'Módulo';
  }
  get description(): string {
    return (this.route.snapshot.data['description'] as string) ?? '';
  }
  get icon(): string {
    return (this.route.snapshot.data['icon'] as string) ?? '◈';
  }
  get initials(): string {
    return (this.auth.session()?.nombre ?? 'U')
      .split(' ')
      .slice(0, 2)
      .map((part) => part[0])
      .join('')
      .toUpperCase();
  }
  logout(): void {
    this.auth.logout();
    location.assign('/login');
  }
}
