import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  AjusteInventarioSolicitud,
  Inventario,
  MovimientoInventario,
} from '../models/inventario.model';

@Injectable({ providedIn: 'root' })
export class InventarioService {
  private readonly http = inject(HttpClient);
  private readonly api = '/api/v1/productos';

  consultar(productoId: number): Observable<Inventario> {
    return this.http.get<Inventario>(`${this.api}/${productoId}/inventario`);
  }

  ajustar(productoId: number, solicitud: AjusteInventarioSolicitud): Observable<Inventario> {
    return this.http.post<Inventario>(`${this.api}/${productoId}/inventario/ajustes`, solicitud);
  }

  listarMovimientos(productoId: number): Observable<MovimientoInventario[]> {
    return this.http.get<MovimientoInventario[]>(
      `${this.api}/${productoId}/inventario/movimientos`,
    );
  }
}
