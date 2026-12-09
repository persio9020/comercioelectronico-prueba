import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ProductoService } from './producto.service';

describe('ProductoService', () => {
  let service: ProductoService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [ProductoService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ProductoService);
    http = TestBed.inject(HttpTestingController);
  });
  afterEach(() => http.verify());

  it('consulta productos enviando filtros y paginación', () => {
    service.buscar({
      orden: 'nombre', direccion: 'asc', pagina: 0, tamano: 10,
      texto: ' nokia ', categoriaId: 2, marcaId: 3, precioMinimo: 100, precioMaximo: 900,
    }).subscribe();

    const req = http.expectOne(r => r.url === '/api/v1/productos');
    expect(req.request.method).toBe('GET');
    expect(req.request.params.get('texto')).toBe('nokia');
    expect(req.request.params.get('categoriaId')).toBe('2');
    expect(req.request.params.get('marcaId')).toBe('3');
    expect(req.request.params.get('pagina')).toBe('0');
    req.flush({ contenido: [], pagina: 0, tamano: 10, totalElementos: 0 });
  });

  it('consulta un producto por identificador', () => {
    service.consultar(12).subscribe();
    const req = http.expectOne('/api/v1/productos/12');
    expect(req.request.method).toBe('GET');
    req.flush({ id: 12 });
  });

  it('crea, actualiza y desactiva productos', () => {
    const solicitud = { nombre: 'Producto test' } as never;
    service.crear(solicitud).subscribe();
    const crear = http.expectOne('/api/v1/productos');
    expect(crear.request.method).toBe('POST');
    crear.flush({ id: 1 });

    service.actualizar(1, solicitud).subscribe();
    const actualizar = http.expectOne('/api/v1/productos/1');
    expect(actualizar.request.method).toBe('PUT');
    actualizar.flush({ id: 1 });

    service.desactivar(1).subscribe();
    const desactivar = http.expectOne('/api/v1/productos/1');
    expect(desactivar.request.method).toBe('DELETE');
    desactivar.flush(null);
  });

  it('consulta categorías y marcas', () => {
    let categoriasRecibidas: unknown;
    service.listarCategorias().subscribe((categorias) => {
      categoriasRecibidas = categorias;
    });
    const categorias = http.expectOne('/api/v1/categorias');
    expect(categorias.request.method).toBe('GET');
    categorias.flush([]);
    expect(categoriasRecibidas).toEqual([]);

    let marcasRecibidas: unknown;
    service.listarMarcas().subscribe((marcas) => {
      marcasRecibidas = marcas;
    });
    const marcas = http.expectOne('/api/v1/marcas');
    expect(marcas.request.method).toBe('GET');
    marcas.flush([]);
    expect(marcasRecibidas).toEqual([]);
  });
});
