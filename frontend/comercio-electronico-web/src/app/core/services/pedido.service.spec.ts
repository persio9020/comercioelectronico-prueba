import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { PedidoService } from './pedido.service';

describe('PedidoService', () => {
  let service: PedidoService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [PedidoService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(PedidoService);
    http = TestBed.inject(HttpTestingController);
  });
  afterEach(() => http.verify());

  it('lista y consulta pedidos', () => {
    service.listar().subscribe();
    const lista = http.expectOne('/api/v1/pedidos');
    expect(lista.request.method).toBe('GET');
    lista.flush([]);

    service.consultar(8).subscribe();
    const detalle = http.expectOne('/api/v1/pedidos/8');
    expect(detalle.request.method).toBe('GET');
    detalle.flush({ id: 8 });
  });

  it('crea un pedido con los productos y datos de entrega', () => {
    const solicitud = {
      destinatario: 'Cliente', direccion: 'Calle 1', ciudad: 'Bogotá',
      departamento: 'Cundinamarca', pais: 'Colombia',
      productos: [{ productoId: 2, cantidad: 1 }],
    } as never;
    service.crear(solicitud).subscribe();
    const req = http.expectOne('/api/v1/pedidos');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(solicitud);
    req.flush({ id: 8, subtotal: 100, descuentoTotal: 10, total: 90 });
  });

  it('ejecuta las transiciones permitidas del flujo de pedidos', () => {
    const acciones = [
      ['/api/v1/pedidos/8/confirmacion', () => service.confirmar(8)],
      ['/api/v1/pedidos/8/preparacion', () => service.preparar(8)],
      ['/api/v1/pedidos/8/completado', () => service.completar(8)],
      ['/api/v1/pedidos/8/cancelacion', () => service.cancelar(8)],
    ] as const;

    for (const [url, ejecutar] of acciones) {
      ejecutar().subscribe();
      const req = http.expectOne(url);
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual({});
      req.flush({ id: 8 });
    }
  });
});
