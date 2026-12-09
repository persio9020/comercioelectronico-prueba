import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { AuthService } from './auth.service';
import { SesionAutenticada } from '../models/sesion-autenticada.model';

describe('AuthService', () => {
  let service: AuthService;
  let http: HttpTestingController;

  const sesion: SesionAutenticada = {
    usuarioId: 7,
    nombre: 'Cliente Prueba',
    correoElectronico: 'cliente@prueba.com',
    roles: ['CLIENTE'],
    token: 'jwt-test-token',
    expiraEnSegundos: 3600,
  };

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [AuthService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AuthService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
    sessionStorage.clear();
  });

  it('inicia sesión, conserva la sesión y almacena el token', () => {
    service.login({ correoElectronico: sesion.correoElectronico, contrasena: 'Clave123' }).subscribe();

    const request = http.expectOne('/api/v1/auth/login');
    expect(request.request.method).toBe('POST');
    request.flush(sesion);

    expect(service.isAuthenticated()).toBe(true);
    expect(service.session()?.token).toBe('jwt-test-token');
    expect(JSON.parse(sessionStorage.getItem('comercio-electronico.session')!).token)
      .toBe('jwt-test-token');
  });

  it('reconoce el rol administrador', () => {
    service.login({ correoElectronico: sesion.correoElectronico, contrasena: 'Clave123' }).subscribe();
    http.expectOne('/api/v1/auth/login').flush({ ...sesion, roles: ['ROLE_ADMINISTRADOR'] });

    expect(service.isAdministrator()).toBe(true);
  });

  it('cierra sesión y elimina la información almacenada', () => {
    sessionStorage.setItem('comercio-electronico.session', JSON.stringify(sesion));
    service = TestBed.inject(AuthService);

    service.logout();

    expect(service.isAuthenticated()).toBe(false);
    expect(service.session()).toBeNull();
    expect(sessionStorage.getItem('comercio-electronico.session')).toBeNull();
  });
});
