package co.com.comercioelectronico.aplicacion.producto.caso_uso;

import co.com.comercioelectronico.aplicacion.comun.puerto.salida.TransaccionPort;
import co.com.comercioelectronico.aplicacion.producto.modelo.*;
import co.com.comercioelectronico.aplicacion.producto.puerto.entrada.GestionarProductoUseCase;
import co.com.comercioelectronico.aplicacion.producto.puerto.salida.*;
import co.com.comercioelectronico.aplicacion.inventario.puerto.salida.InventarioRepositorioPort;
import co.com.comercioelectronico.dominio.excepcion.RecursoNoEncontradoException;
import co.com.comercioelectronico.dominio.excepcion.ReglaNegocioException;
import co.com.comercioelectronico.dominio.modelo.*;
import co.com.comercioelectronico.dominio.regla.ReglaProducto;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class GestionarProducto implements GestionarProductoUseCase {
    private static final ZoneId ZONA_HORARIA = ZoneId.of("America/Bogota");
    private final ProductoRepositorioPort productos;
    private final CatalogoProductoPort catalogos;
    private final InventarioRepositorioPort inventarios;
    private final TransaccionPort transacciones;
    private final AuditoriaProductoPort auditoria;
    private final ReglaProducto regla;

    public GestionarProducto(
            ProductoRepositorioPort productos,
            CatalogoProductoPort catalogos,
            InventarioRepositorioPort inventarios,
            TransaccionPort transacciones,
            AuditoriaProductoPort auditoria,
            ReglaProducto regla) {
        this.productos = Objects.requireNonNull(productos);
        this.catalogos = Objects.requireNonNull(catalogos);
        this.inventarios = Objects.requireNonNull(inventarios);
        this.transacciones = Objects.requireNonNull(transacciones);
        this.auditoria = Objects.requireNonNull(auditoria);
        this.regla = Objects.requireNonNull(regla);
    }

    @Override
    public Mono<Producto> crear(Long usuarioActorId, ProductoSolicitud solicitud) {
        validar(solicitud);
        return transacciones.ejecutar(() ->
                productos.buscarPorSku(solicitud.sku().trim())
                        .flatMap(existente -> Mono.<Producto>error(
                                new ReglaNegocioException("Ya existe un producto con el SKU indicado.")))
                        .switchIfEmpty(Mono.defer(() ->
                                Mono.zip(
                                        catalogos.buscarCategoriaActiva(solicitud.categoriaId()),
                                        catalogos.buscarMarcaActiva(solicitud.marcaId()),
                                        catalogos.buscarEstadoPorCodigo("ACTIVO"))
                                .map(catalogosEncontrados -> Producto.builder()
                                        .sku(solicitud.sku().trim())
                                        .nombre(solicitud.nombre().trim())
                                        .descripcion(normalizarDescripcion(solicitud.descripcion()))
                                        .precioVenta(solicitud.precioVenta())
                                        .categoria(catalogosEncontrados.getT1())
                                        .marca(catalogosEncontrados.getT2())
                                        .estado(catalogosEncontrados.getT3())
                                        .fechaCreacion(LocalDateTime.now(ZONA_HORARIA))
                                        .fechaActualizacion(LocalDateTime.now(ZONA_HORARIA))
                                        .build())
                                .flatMap(producto -> {
                                    regla.validarCreacion(producto);
                                    return productos.guardar(producto);
                                })))
                        .flatMap(producto -> inventarios.crearInicial(producto)
                                .then(auditoria.registrar(usuarioActorId, "CREACION", producto.getId(),
                                        null, snapshot(producto)))
                                .thenReturn(producto)));
    }

    @Override
    public Mono<Producto> consultar(Long id) {
        validarId(id);
        return productos.buscarPorId(id)
                .switchIfEmpty(Mono.error(noEncontrado(id)));
    }

    @Override
    public Mono<co.com.comercioelectronico.aplicacion.comun.modelo.Pagina<Producto>> buscar(
            FiltroProductos filtro) {
        return productos.buscar(Objects.requireNonNull(filtro, "Los filtros son obligatorios."));
    }

    @Override
    public Mono<Producto> actualizar(Long usuarioActorId, Long id, ActualizacionProducto solicitud) {
        validarId(id);
        validar(solicitud);
        return transacciones.ejecutar(() ->
                consultar(id).flatMap(producto -> {
                    Map<String, Object> anterior = snapshot(producto);
                    return productos.buscarPorSku(solicitud.sku().trim())
                            .filter(otro -> !otro.getId().equals(producto.getId()))
                            .flatMap(otro -> Mono.<Producto>error(
                                    new ReglaNegocioException("El SKU ya está asociado a otro producto.")))
                            .switchIfEmpty(Mono.defer(() ->
                                    Mono.zip(
                                            catalogos.buscarCategoriaActiva(solicitud.categoriaId()),
                                            catalogos.buscarMarcaActiva(solicitud.marcaId()))
                                    .flatMap(catalogosEncontrados -> {
                                        producto.setSku(solicitud.sku().trim());
                                        producto.setNombre(solicitud.nombre().trim());
                                        producto.setDescripcion(normalizarDescripcion(solicitud.descripcion()));
                                        producto.setPrecioVenta(solicitud.precioVenta());
                                        producto.setCategoria(catalogosEncontrados.getT1());
                                        producto.setMarca(catalogosEncontrados.getT2());
                                        producto.setFechaActualizacion(LocalDateTime.now(ZONA_HORARIA));
                                        regla.validarActualizacion(producto);
                                        return productos.guardar(producto)
                                                .flatMap(guardado -> auditoria.registrar(
                                                        usuarioActorId, "ACTUALIZACION", guardado.getId(),
                                                        anterior, snapshot(guardado))
                                                        .thenReturn(guardado));
                                    })));
                }));
    }

    @Override
    public Mono<Void> desactivar(Long usuarioActorId, Long id) {
        validarId(id);
        return transacciones.ejecutar(() ->
                consultar(id).flatMap(producto -> {
                    Map<String, Object> anterior = snapshot(producto);
                    return productos.desactivar(id)
                            .then(auditoria.registrar(usuarioActorId, "DESACTIVACION", id, anterior,
                                    Map.of("estado", "INACTIVO")));
                }));
    }

    private void validar(ProductoSolicitud solicitud) {
        if (solicitud == null) {
            throw new ReglaNegocioException("La solicitud del producto es obligatoria.");
        }
        validarCampos(solicitud.sku(), solicitud.nombre(), solicitud.precioVenta(),
                solicitud.categoriaId(), solicitud.marcaId());
    }

    private void validar(ActualizacionProducto solicitud) {
        if (solicitud == null) {
            throw new ReglaNegocioException("La solicitud de actualización es obligatoria.");
        }
        validarCampos(solicitud.sku(), solicitud.nombre(), solicitud.precioVenta(),
                solicitud.categoriaId(), solicitud.marcaId());
    }

    private void validarCampos(String sku, String nombre, java.math.BigDecimal precio,
                               Long categoriaId, Long marcaId) {
        if (sku == null || sku.isBlank() || sku.trim().length() > 80) {
            throw new ReglaNegocioException("El SKU es obligatorio y no puede superar 80 caracteres.");
        }
        if (nombre == null || nombre.isBlank() || nombre.trim().length() > 180) {
            throw new ReglaNegocioException("El nombre es obligatorio y no puede superar 180 caracteres.");
        }
        if (precio == null || precio.signum() < 0 || precio.scale() > 2
                || precio.precision() > 15) {
            throw new ReglaNegocioException("El precio debe ser válido, no negativo y admitir máximo dos decimales.");
        }
        if (categoriaId == null || categoriaId <= 0) {
            throw new ReglaNegocioException("Debe seleccionar una categoría válida.");
        }
        if (marcaId == null || marcaId <= 0) {
            throw new ReglaNegocioException("Debe seleccionar una marca válida.");
        }
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new ReglaNegocioException("El identificador del producto debe ser positivo.");
        }
    }

    private String normalizarDescripcion(String descripcion) {
        return descripcion == null || descripcion.isBlank() ? null : descripcion.trim();
    }

    private Map<String, Object> snapshot(Producto producto) {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("sku", producto.getSku());
        datos.put("nombre", producto.getNombre());
        datos.put("descripcion", producto.getDescripcion());
        datos.put("precioVenta", producto.getPrecioVenta());
        datos.put("categoriaId", producto.getCategoria() == null ? null : producto.getCategoria().getId());
        datos.put("marcaId", producto.getMarca() == null ? null : producto.getMarca().getId());
        datos.put("estado", producto.getEstado() == null ? null : producto.getEstado().getCodigo());
        return datos;
    }

    private RecursoNoEncontradoException noEncontrado(Long id) {
        return new RecursoNoEncontradoException(
                "No se encontró el producto con identificador " + id + ".");
    }
}
