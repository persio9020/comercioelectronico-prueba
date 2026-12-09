import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  ActualizacionUsuarioSolicitud, PaginaUsuarios, RegistroUsuarioSolicitud, Usuario
} from '../models/usuario.model';

@Injectable({ providedIn: 'root' })
export class UsuarioService {
  private readonly http = inject(HttpClient);
  private readonly api = '/api/v1/usuarios';

  listar(texto: string, estado: string, pagina: number, tamano: number): Observable<PaginaUsuarios> {
    let params = new HttpParams().set('pagina', pagina).set('tamano', tamano);
    if (texto.trim()) params = params.set('texto', texto.trim());
    if (estado) params = params.set('estado', estado);
    return this.http.get<PaginaUsuarios>(this.api, { params });
  }
  consultar(id: number): Observable<Usuario> {
    return this.http.get<Usuario>(`${this.api}/${id}`);
  }
  registrar(solicitud: RegistroUsuarioSolicitud): Observable<Usuario> {
    return this.http.post<Usuario>(this.api, solicitud);
  }
  actualizar(id: number, solicitud: ActualizacionUsuarioSolicitud): Observable<Usuario> {
    return this.http.put<Usuario>(`${this.api}/${id}`, solicitud);
  }
  desactivar(id: number): Observable<Usuario> {
    return this.http.delete<Usuario>(`${this.api}/${id}`);
  }
  cambiarEstado(id: number, codigoEstado: string): Observable<Usuario> {
    return this.http.patch<Usuario>(`${this.api}/${id}/estado`, { codigoEstado });
  }
  asignarRol(id: number, nombreRol: string): Observable<Usuario> {
    return this.http.patch<Usuario>(`${this.api}/${id}/roles`, { nombreRol });
  }
}
