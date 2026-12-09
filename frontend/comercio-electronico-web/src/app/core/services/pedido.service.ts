import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CrearPedidoSolicitud, Pedido } from '../models/pedido.model';

@Injectable({ providedIn: 'root' })
export class PedidoService {
  private readonly http = inject(HttpClient);
  private readonly api = '/api/v1/pedidos';

  listar(): Observable<Pedido[]> {
    return this.http.get<Pedido[]>(this.api);
  }

  consultar(id: number): Observable<Pedido> {
    return this.http.get<Pedido>(`${this.api}/${id}`);
  }

  crear(solicitud: CrearPedidoSolicitud): Observable<Pedido> {
    return this.http.post<Pedido>(this.api, solicitud);
  }

  confirmar(id: number): Observable<Pedido> {
    return this.http.post<Pedido>(`${this.api}/${id}/confirmacion`, {});
  }

  preparar(id: number): Observable<Pedido> {
    return this.http.post<Pedido>(`${this.api}/${id}/preparacion`, {});
  }

  completar(id: number): Observable<Pedido> {
    return this.http.post<Pedido>(`${this.api}/${id}/completado`, {});
  }

  cancelar(id: number): Observable<Pedido> {
    return this.http.post<Pedido>(`${this.api}/${id}/cancelacion`, {});
  }
}
