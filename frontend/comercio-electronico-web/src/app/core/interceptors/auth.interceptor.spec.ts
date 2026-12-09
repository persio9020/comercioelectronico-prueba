import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { authInterceptor } from './auth.interceptor';
import { AuthService } from '../services/auth.service';

describe('authInterceptor', () => {
  let http: HttpTestingController;
  let client: HttpClient;
  const auth = { session: vi.fn() };

  beforeEach(() => {
    auth.session.mockReset();
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        { provide: AuthService, useValue: auth },
      ],
    });
    client = TestBed.inject(HttpClient);
    http = TestBed.inject(HttpTestingController);
  });
  afterEach(() => http.verify());

  it('agrega el token Bearer a las peticiones autenticadas', () => {
    auth.session.mockReturnValue({ token: 'token-123' });
    client.get('/api/v1/productos').subscribe();
    const req = http.expectOne('/api/v1/productos');
    expect(req.request.headers.get('Authorization')).toBe('Bearer token-123');
    req.flush([]);
  });

  it('no agrega token al endpoint de login', () => {
    auth.session.mockReturnValue({ token: 'token-123' });
    client.post('/api/v1/auth/login', {}).subscribe();
    const req = http.expectOne('/api/v1/auth/login');
    expect(req.request.headers.has('Authorization')).toBe(false);
    req.flush({});
  });

  it('no agrega encabezado cuando no hay sesión', () => {
    auth.session.mockReturnValue(null);
    client.get('/api/v1/productos').subscribe();
    const req = http.expectOne('/api/v1/productos');
    expect(req.request.headers.has('Authorization')).toBe(false);
    req.flush([]);
  });
});
