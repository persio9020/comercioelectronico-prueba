import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { UsuarioService } from './usuario.service';

describe('UsuarioService', () => {
  let service: UsuarioService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [UsuarioService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(UsuarioService);
    http = TestBed.inject(HttpTestingController);
  });
  afterEach(() => http.verify());

  it('lista usuarios con texto, estado y paginación', () => {
    service.listar('Ana', 'ACTIVO', 0, 10).subscribe();
    const req = http.expectOne(r => r.url === '/api/v1/usuarios');
    expect(req.request.method).toBe('GET');
    expect(req.request.params.get('texto')).toBe('Ana');
    expect(req.request.params.get('estado')).toBe('ACTIVO');
    expect(req.request.params.get('tamano')).toBe('10');
    req.flush({ contenido: [], pagina: 0, tamano: 10, totalElementos: 0 });
  });

  it('registra y consulta un usuario', () => {
    const solicitud = {
      nombre: 'Ana', apellido: 'Prueba',
      correoElectronico: 'ana@prueba.com', contrasena: 'Clave123',
    };
    service.registrar(solicitud).subscribe();
    const crear = http.expectOne('/api/v1/usuarios');
    expect(crear.request.method).toBe('POST');
    crear.flush({ id: 2 });

    service.consultar(2).subscribe();
    const detalle = http.expectOne('/api/v1/usuarios/2');
    expect(detalle.request.method).toBe('GET');
    detalle.flush({ id: 2 });
  });

  it('actualiza, cambia estado, asigna rol y desactiva usuario', () => {
    service.actualizar(2, {
      nombre: 'Ana', apellido: 'Pérez', correoElectronico: 'ana@prueba.com',
    }).subscribe();
    const actualizar = http.expectOne('/api/v1/usuarios/2');
    expect(actualizar.request.method).toBe('PUT');
    actualizar.flush({ id: 2 });

    service.cambiarEstado(2, 'INACTIVO').subscribe();
    const estado = http.expectOne('/api/v1/usuarios/2/estado');
    expect(estado.request.method).toBe('PATCH');
    expect(estado.request.body).toEqual({ codigoEstado: 'INACTIVO' });
    estado.flush({ id: 2 });

    service.asignarRol(2, 'ADMINISTRADOR').subscribe();
    const rol = http.expectOne('/api/v1/usuarios/2/roles');
    expect(rol.request.method).toBe('PATCH');
    expect(rol.request.body).toEqual({ nombreRol: 'ADMINISTRADOR' });
    rol.flush({ id: 2 });

    service.desactivar(2).subscribe();
    const desactivar = http.expectOne('/api/v1/usuarios/2');
    expect(desactivar.request.method).toBe('DELETE');
    desactivar.flush({ id: 2 });
  });
});
