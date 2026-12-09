import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export type TipoReporte = 'productos-activos' | 'top-productos' | 'top-clientes';

@Injectable({ providedIn: 'root' })
export class ReportesService {
  private readonly http = inject(HttpClient);
  private readonly api = '/api/v1/reportes';

  descargar(tipo: TipoReporte): Observable<Blob> {
    return this.http.get(`${this.api}/${tipo}`, { responseType: 'blob' });
  }
}
