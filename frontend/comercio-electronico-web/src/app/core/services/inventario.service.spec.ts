import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { InventarioService } from './inventario.service';

describe('InventarioService', () => {
  let service: InventarioService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [InventarioService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(InventarioService);
    http = TestBed.inject(HttpTestingController);
  });
  afterEach(() => http.verify());

  it('consulta las existencias de un producto', () => {
    service.consultar(5).subscribe();
    const req = http.expectOne('/api/v1/productos/5/inventario');
    expect(req.request.method).toBe('GET');
    req.flush({ productoId: 5, stockFisico: 10, stockReservado: 2, stockDisponible: 8 });
  });

  it('registra un ajuste de inventario', () => {
    const solicitud = { tipoMovimiento: 'ENTRADA', cantidad: 4, motivo: 'Reposición' } as never;
    service.ajustar(5, solicitud).subscribe();
    const req = http.expectOne('/api/v1/productos/5/inventario/ajustes');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(solicitud);
    req.flush({ productoId: 5 });
  });

  it('consulta el historial de movimientos', () => {
    service.listarMovimientos(5).subscribe();
    const req = http.expectOne('/api/v1/productos/5/inventario/movimientos');
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });
});
