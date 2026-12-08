package co.com.comercioelectronico.aplicacion.producto.caso_uso;

import co.com.comercioelectronico.aplicacion.comun.puerto.salida.TransaccionPort;
import co.com.comercioelectronico.aplicacion.producto.modelo.*;
import co.com.comercioelectronico.aplicacion.producto.puerto.entrada.GestionarProductoUseCase;
import co.com.comercioelectronico.aplicacion.producto.puerto.salida.*;
import co.com.comercioelectronico.aplicacion.inventario.puerto.salida.InventarioRepositorioPort;
import co.com.comercioelectronico.dominio.excepcion.RecursoNoEncontradoException;
import co.com.comercioelectronico.dominio.modelo.*;
import co.com.comercioelectronico.dominio.regla.ReglaProducto;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Objects;

public class GestionarProducto implements GestionarProductoUseCase {
    private final ProductoRepositorioPort productos;
    private final CatalogoProductoPort catalogos;
    private final InventarioRepositorioPort inventarios;
    private final TransaccionPort transacciones;
    private final ReglaProducto regla;

    public GestionarProducto(ProductoRepositorioPort productos, CatalogoProductoPort catalogos, InventarioRepositorioPort inventarios, TransaccionPort transacciones, ReglaProducto regla) {
        this.productos = Objects.requireNonNull(productos);
        this.catalogos = Objects.requireNonNull(catalogos);
        this.inventarios = Objects.requireNonNull(inventarios);
        this.transacciones = Objects.requireNonNull(transacciones);
        this.regla = Objects.requireNonNull(regla);
    }

    @Override
    public Mono<Producto> crear(ProductoSolicitud s) {
        validar(s);
        return transacciones.ejecutar(() -> productos.buscarPorSku(s.sku().trim()).flatMap(p -> Mono.<Producto>error(new IllegalArgumentException("Ya existe un producto con el SKU indicado"))).switchIfEmpty(Mono.defer(() -> Mono.zip(catalogos.buscarCategoriaActiva(s.categoriaId()), catalogos.buscarMarcaActiva(s.marcaId()), catalogos.buscarEstadoPorCodigo("ACTIVO")).map(t -> Producto.builder().sku(s.sku().trim()).nombre(s.nombre().trim()).descripcion(s.descripcion()).precioVenta(s.precioVenta()).categoria(t.getT1()).marca(t.getT2()).estado(t.getT3()).fechaCreacion(LocalDateTime.now()).fechaActualizacion(LocalDateTime.now()).build()).flatMap(p -> {
            regla.validarCreacion(p);
            return productos.guardar(p);
        }))).flatMap(p -> inventarios.crearInicial(p).thenReturn(p)));
    }

    @Override
    public Mono<Producto> consultar(Long id) {
        return productos.buscarPorId(id).switchIfEmpty(Mono.error(noEncontrado(id)));
    }

    @Override
    public Mono<co.com.comercioelectronico.aplicacion.comun.modelo.Pagina<Producto>> buscar(FiltroProductos f) {
        return productos.buscar(Objects.requireNonNull(f));
    }

    @Override
    public Mono<Producto> actualizar(Long id, ActualizacionProducto s) {
        Objects.requireNonNull(s);
        return transacciones.ejecutar(() -> consultar(id).flatMap(p -> Mono.zip(catalogos.buscarCategoriaActiva(s.categoriaId()), catalogos.buscarMarcaActiva(s.marcaId())).flatMap(t -> {
            p.setNombre(s.nombre());
            p.setDescripcion(s.descripcion());
            p.setPrecioVenta(s.precioVenta());
            p.setCategoria(t.getT1());
            p.setMarca(t.getT2());
            p.setFechaActualizacion(LocalDateTime.now());
            regla.validarActualizacion(p);
            return productos.guardar(p);
        })));
    }

    @Override
    public Mono<Void> desactivar(Long id) {
        return transacciones.ejecutar(() -> consultar(id).flatMap(p -> productos.desactivar(id)));
    }

    private void validar(ProductoSolicitud s) {
        Objects.requireNonNull(s, "La solicitud es obligatoria");
        if (s.sku() == null || s.sku().isBlank()) throw new IllegalArgumentException("El SKU es obligatorio");
        if (s.nombre() == null || s.nombre().isBlank()) throw new IllegalArgumentException("El nombre es obligatorio");
        if (s.precioVenta() == null || s.precioVenta().signum() < 0 || s.precioVenta().scale() > 2)
            throw new IllegalArgumentException("El precio debe ser mayor o igual a cero y admitir máximo dos decimales");
        Objects.requireNonNull(s.categoriaId(), "La categoría es obligatoria");
        Objects.requireNonNull(s.marcaId(), "La marca es obligatoria");
    }

    private RecursoNoEncontradoException noEncontrado(Long id) {
        return new RecursoNoEncontradoException("No se encontró el producto con identificador " + id);
    }
}
