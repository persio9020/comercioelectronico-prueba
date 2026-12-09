import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { AuthService } from '../../core/services/auth.service';
import { ReportesService, TipoReporte } from '../../core/services/reportes.service';

@Component({
  selector: 'app-reportes',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './reportes.component.html',
  styleUrl: './reportes.component.css',
})
export class ReportesComponent {
  readonly auth = inject(AuthService);
  private readonly reportes = inject(ReportesService);
  readonly descargando = signal<TipoReporte | null>(null);
  readonly error = signal('');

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

  descargar(tipo: TipoReporte): void {
    this.error.set('');
    this.descargando.set(tipo);
    this.reportes.descargar(tipo)
      .pipe(finalize(() => this.descargando.set(null)))
      .subscribe({
        next: (archivo) => {
          const url = URL.createObjectURL(archivo);
          const enlace = document.createElement('a');
          const nombres: Record<TipoReporte, string> = {
            'productos-activos': 'productos-activos',
            'top-productos': 'top-5-productos',
            'top-clientes': 'top-5-clientes-frecuentes',
          };
          enlace.href = url;
          enlace.download = `${nombres[tipo]}-${new Date().toISOString().slice(0, 10).replaceAll('-', '')}.csv`;
          enlace.click();
          URL.revokeObjectURL(url);
        },
        error: () => this.error.set('No fue posible generar el reporte. Verifica tu sesión e inténtalo nuevamente.'),
      });
  }
}
