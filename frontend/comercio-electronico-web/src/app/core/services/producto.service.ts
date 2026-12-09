import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  Categoria,
  FiltroProducto,
  Marca,
  Producto,
  ProductoPagina,
  ProductoSolicitud,
} from '../models/producto.model';

@Injectable({ providedIn: 'root' })
export class ProductoService {
  private readonly api = '/api/v1';

  constructor(private readonly http: HttpClient) {}

  buscar(filtro: FiltroProducto): Observable<ProductoPagina> {
    let params = new HttpParams()
      .set('orden', filtro.orden)
      .set('direccion', filtro.direccion)
      .set('pagina', filtro.pagina)
      .set('tamano', filtro.tamano);

    if (filtro.texto?.trim()) params = params.set('texto', filtro.texto.trim());
    if (filtro.categoriaId !== undefined) params = params.set('categoriaId', filtro.categoriaId);
    if (filtro.marcaId !== undefined) params = params.set('marcaId', filtro.marcaId);
    if (filtro.precioMinimo !== undefined) params = params.set('precioMinimo', filtro.precioMinimo);
    if (filtro.precioMaximo !== undefined) params = params.set('precioMaximo', filtro.precioMaximo);

    return this.http.get<ProductoPagina>(`${this.api}/productos`, { params });
  }

  consultar(id: number): Observable<Producto> {
    return this.http.get<Producto>(`${this.api}/productos/${id}`);
  }

  listarCategorias(): Observable<Categoria[]> {
    return this.http.get<Categoria[]>(`${this.api}/categorias`);
  }

  listarMarcas(): Observable<Marca[]> {
    return this.http.get<Marca[]>(`${this.api}/marcas`);
  }

  crear(solicitud: ProductoSolicitud): Observable<Producto> {
    return this.http.post<Producto>(`${this.api}/productos`, solicitud);
  }

  actualizar(id: number, solicitud: ProductoSolicitud): Observable<Producto> {
    return this.http.put<Producto>(`${this.api}/productos/${id}`, solicitud);
  }

  desactivar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.api}/productos/${id}`);
  }
}
