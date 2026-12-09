import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { PedidosComponent } from './pedidos.component';
import { AuthService } from '../../core/services/auth.service';
import { PedidoService } from '../../core/services/pedido.service';
import { ProductoService } from '../../core/services/producto.service';

describe('PedidosComponent', () => {
  let pedidoService: Record<string, ReturnType<typeof vi.fn>>;
  let productoService: { buscar: ReturnType<typeof vi.fn> };
  let auth: { session: ReturnType<typeof vi.fn>; isAdministrator: ReturnType<typeof vi.fn>; logout: ReturnType<typeof vi.fn> };

  beforeEach(async () => {
    pedidoService = {
      listar: vi.fn().mockReturnValue(of([])),
      consultar: vi.fn().mockReturnValue(of({ id: 1, detalles: [] })),
      crear: vi.fn().mockReturnValue(of({
        id: 1, numero: 'PED-1', subtotal: 100000, descuentoTotal: 50000, total: 50000,
      })),
      confirmar: vi.fn(), preparar: vi.fn(), completar: vi.fn(), cancelar: vi.fn(),
    };
    productoService = {
      buscar: vi.fn().mockReturnValue(of({ contenido: [], pagina: 0, tamano: 100, totalElementos: 0 })),
    };
    auth = {
      session: vi.fn().mockReturnValue({ nombre: 'Cliente Prueba', roles: ['CLIENTE'] }),
      isAdministrator: vi.fn().mockReturnValue(false),
      logout: vi.fn(),
    };
    await TestBed.configureTestingModule({
      imports: [PedidosComponent],
      providers: [
        provideRouter([]),
        { provide: PedidoService, useValue: pedidoService },
        { provide: ProductoService, useValue: productoService },
        { provide: AuthService, useValue: auth },
      ],
    }).compileComponents();
  });

  it('carga pedidos y catálogo al iniciar', () => {
    const fixture = TestBed.createComponent(PedidosComponent);
    fixture.detectChanges();
    expect(pedidoService['listar']).toHaveBeenCalled();
    expect(productoService.buscar).toHaveBeenCalled();
  });

  it('calcula el subtotal estimado de las líneas agregadas', () => {
    const fixture = TestBed.createComponent(PedidosComponent);
    const component = fixture.componentInstance;
    component.productos = [{ id: 3, sku: 'SKU-3', nombre: 'Producto', precioVenta: 25000, estado: 'ACTIVO' }];
    component.productoId = 3;
    component.cantidad = 2;
    component.agregarProducto();
    expect(component.subtotalEstimado).toBe(50000);
  });

  it('no crea pedido si no hay productos agregados', () => {
    const component = TestBed.createComponent(PedidosComponent).componentInstance;
    component.crearPedido();
    expect(component.error).toContain('Agrega al menos un producto');
    expect(pedidoService['crear']).not.toHaveBeenCalled();
  });

  it('envía la solicitud y presenta el porcentaje real devuelto por backend', () => {
    const component = TestBed.createComponent(PedidosComponent).componentInstance;
    component.lineas = [{ productoId: 3, cantidad: 2, nombre: 'Producto', precio: 50000 }];
    component.formulario = {
      destinatario: 'Cliente', telefono: '', direccion: 'Calle 1', complemento: '',
      ciudad: 'Bogotá', departamento: 'Cundinamarca', codigoPostal: '', pais: 'Colombia',
    };

    component.crearPedido();

    expect(pedidoService['crear']).toHaveBeenCalledWith(
      expect.objectContaining({
        productos: [{ productoId: 3, cantidad: 2 }],
      }),
    );
    expect(component.mensaje).toContain('50%');
    expect(component.mensaje).toContain('PED-1');
  });
});
