package co.com.comercioelectronico.aplicacion.inventario.caso_uso;

import co.com.comercioelectronico.aplicacion.comun.puerto.salida.TransaccionPort;
import co.com.comercioelectronico.aplicacion.inventario.modelo.AjusteInventarioSolicitud;
import co.com.comercioelectronico.aplicacion.inventario.puerto.entrada.GestionarInventarioUseCase;
import co.com.comercioelectronico.aplicacion.inventario.puerto.salida.AuditoriaInventarioPort;
import co.com.comercioelectronico.aplicacion.inventario.puerto.salida.InventarioRepositorioPort;
import co.com.comercioelectronico.aplicacion.inventario.puerto.salida.MovimientoInventarioRepositorioPort;
import co.com.comercioelectronico.aplicacion.inventario.puerto.salida.UsuarioResponsablePort;
import co.com.comercioelectronico.aplicacion.producto.puerto.salida.ProductoRepositorioPort;
import co.com.comercioelectronico.dominio.enumeracion.TipoMovimientoInventario;
import co.com.comercioelectronico.dominio.excepcion.RecursoNoEncontradoException;
import co.com.comercioelectronico.dominio.modelo.Inventario;
import co.com.comercioelectronico.dominio.modelo.MovimientoInventario;
import co.com.comercioelectronico.dominio.modelo.Producto;
import co.com.comercioelectronico.dominio.modelo.Usuario;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class GestionarInventario implements GestionarInventarioUseCase {
    private static final ZoneId ZONA_HORARIA = ZoneId.of("America/Bogota");
    private static final String PRODUCTO_ACTIVO_NO_ENCONTRADO =
            "No existe un producto activo con identificador ";
    private final InventarioRepositorioPort inventarios;
    private final MovimientoInventarioRepositorioPort movimientos;
    private final ProductoRepositorioPort productos;
    private final UsuarioResponsablePort usuarios;
    private final AuditoriaInventarioPort auditoria;
    private final TransaccionPort transacciones;

    public GestionarInventario(
            InventarioRepositorioPort inventarios,
            MovimientoInventarioRepositorioPort movimientos,
            ProductoRepositorioPort productos,
            UsuarioResponsablePort usuarios,
            AuditoriaInventarioPort auditoria,
            TransaccionPort transacciones) {
        this.inventarios = Objects.requireNonNull(inventarios);
        this.movimientos = Objects.requireNonNull(movimientos);
        this.productos = Objects.requireNonNull(productos);
        this.usuarios = Objects.requireNonNull(usuarios);
        this.auditoria = Objects.requireNonNull(auditoria);
        this.transacciones = Objects.requireNonNull(transacciones);
    }

    @Override
    public Mono<Inventario> consultarPorProducto(Long productoId) {
        if (productoId == null || productoId <= 0) {
            return Mono.error(new IllegalArgumentException("El identificador del producto debe ser positivo"));
        }
        return productos.buscarPorId(productoId)
                .switchIfEmpty(Mono.error(new RecursoNoEncontradoException(
                        PRODUCTO_ACTIVO_NO_ENCONTRADO + productoId)))
                .then(inventarios.buscarPorProducto(productoId)
                        .switchIfEmpty(Mono.error(new RecursoNoEncontradoException(
                                "No existe inventario para el producto " + productoId))));
    }

    @Override
    public Mono<Inventario> ajustar(AjusteInventarioSolicitud solicitud) {
        return Mono.defer(() -> {
            validar(solicitud);

            return transacciones.ejecutar(() ->
                    productos.buscarPorId(solicitud.productoId())
                            .switchIfEmpty(Mono.error(
                                    new RecursoNoEncontradoException(
                                            PRODUCTO_ACTIVO_NO_ENCONTRADO + solicitud.productoId()
                                    )
                            ))
                            .flatMap(producto ->
                                    procesarAjuste(producto, solicitud)
                            )
            );
        });
    }


    private Mono<Inventario> procesarAjuste(
            Producto producto,
            AjusteInventarioSolicitud solicitud) {

        return validarProductoActivo(producto)
                .then(
                        inventarios.buscarPorProductoParaActualizar(
                                        solicitud.productoId()
                                )
                                .switchIfEmpty(Mono.error(
                                        new RecursoNoEncontradoException(
                                                "No existe inventario para el producto "
                                                        + solicitud.productoId()
                                        )
                                ))
                                .flatMap(inventario ->
                                        usuarios.buscarPorId(
                                                        solicitud.usuarioResponsableId()
                                                )
                                                .flatMap(usuario ->
                                                        aplicarAjuste(
                                                                producto,
                                                                inventario,
                                                                usuario,
                                                                solicitud
                                                        )
                                                )
                                )
                );
    }

    @Override
    public reactor.core.publisher.Flux<MovimientoInventario> listarMovimientos(Long productoId) {
        if (productoId == null || productoId <= 0) {
            return reactor.core.publisher.Flux.error(
                    new IllegalArgumentException("El identificador del producto debe ser positivo"));
        }
        return productos.buscarPorId(productoId)
                .switchIfEmpty(Mono.error(new RecursoNoEncontradoException(
                        PRODUCTO_ACTIVO_NO_ENCONTRADO + productoId)))
                .thenMany(movimientos.listarPorProducto(productoId));
    }

    private Mono<Inventario> validarProductoActivo(Producto producto) {
        if (producto.getEstado() == null
                || !"ACTIVO".equalsIgnoreCase(producto.getEstado().getCodigo())) {
            return Mono.error(new IllegalArgumentException(
                    "No se puede ajustar inventario de un producto inactivo"));
        }
        return Mono.empty();
    }

    private Mono<Inventario> aplicarAjuste(
            Producto producto,
            Inventario inventario,
            Usuario usuario,
            AjusteInventarioSolicitud solicitud) {

        int fisicoAntes = Objects.requireNonNull(inventario.getStockActual(), "Stock actual no disponible");
        int reservadoAntes = Objects.requireNonNull(inventario.getStockReservado(), "Stock reservado no disponible");
        int cantidad = solicitud.cantidad();

        if (fisicoAntes < 0 || reservadoAntes < 0 || reservadoAntes > fisicoAntes) {
            return Mono.error(new IllegalStateException("El inventario tiene cantidades inconsistentes"));
        }

        final int fisicoDespues;
        try {
            fisicoDespues = switch (solicitud.tipoMovimiento()) {
                case ENTRADA, AJUSTE_POSITIVO -> Math.addExact(fisicoAntes, cantidad);
                case SALIDA, AJUSTE_NEGATIVO -> {
                    int nuevoStock = fisicoAntes - cantidad;
                    if (nuevoStock < reservadoAntes) {
                        throw new IllegalArgumentException(
                                "La salida no puede reducir el stock por debajo de las unidades reservadas");
                    }
                    yield nuevoStock;
                }
                default -> throw new IllegalArgumentException(
                        "El tipo de movimiento no corresponde a un ajuste manual. Use ENTRADA, SALIDA, AJUSTE_POSITIVO o AJUSTE_NEGATIVO.");
            };
        } catch (ArithmeticException ex) {
            return Mono.error(new IllegalArgumentException("El ajuste supera la capacidad máxima de inventario", ex));
        } catch (IllegalArgumentException ex) {
            return Mono.error(ex);
        }

        inventario.setStockActual(fisicoDespues);
        inventario.setFechaActualizacion(LocalDateTime.now(ZONA_HORARIA));

        MovimientoInventario movimiento = MovimientoInventario.builder()
                .producto(producto)
                .usuarioResponsable(usuario)
                .tipoMovimiento(solicitud.tipoMovimiento())
                .cantidad(cantidad)
                .stockFisicoAnterior(fisicoAntes)
                .stockFisicoPosterior(fisicoDespues)
                .stockReservadoAnterior(reservadoAntes)
                .stockReservadoPosterior(reservadoAntes)
                .motivo(solicitud.motivo())
                .fechaMovimiento(LocalDateTime.now(ZONA_HORARIA))
                .build();

        Map<String, Object> anteriores = new LinkedHashMap<>();
        anteriores.put("stockActual", fisicoAntes);
        anteriores.put("stockReservado", reservadoAntes);

        Map<String, Object> nuevos = new LinkedHashMap<>();
        nuevos.put("tipoMovimiento", solicitud.tipoMovimiento().name());
        nuevos.put("cantidad", cantidad);
        nuevos.put("stockActual", fisicoDespues);
        nuevos.put("stockReservado", reservadoAntes);
        nuevos.put("motivo", solicitud.motivo());

        return inventarios.guardar(inventario)
                .then(movimientos.guardar(movimiento))
                .then(auditoria.registrar(
                        usuario.getId(),
                        producto.getId(),
                        "AJUSTE_INVENTARIO",
                        anteriores,
                        nuevos))
                .thenReturn(inventario);
    }

    private void validar(AjusteInventarioSolicitud solicitud) {
        Objects.requireNonNull(solicitud, "La solicitud es obligatoria");
        if (solicitud.productoId() == null || solicitud.productoId() <= 0) {
            throw new IllegalArgumentException("El producto es obligatorio");
        }
        if (solicitud.usuarioResponsableId() == null || solicitud.usuarioResponsableId() <= 0) {
            throw new IllegalArgumentException("El usuario responsable es obligatorio");
        }
        Objects.requireNonNull(solicitud.tipoMovimiento(), "El tipo de movimiento es obligatorio");
        if (solicitud.cantidad() == null || solicitud.cantidad() <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
        if (solicitud.motivo() != null && solicitud.motivo().length() > 255) {
            throw new IllegalArgumentException("El motivo no puede superar 255 caracteres");
        }
        if (solicitud.tipoMovimiento() == TipoMovimientoInventario.RESERVA
                || solicitud.tipoMovimiento() == TipoMovimientoInventario.LIBERACION) {
            throw new IllegalArgumentException(
                    "RESERVA y LIBERACION se gestionarán desde el flujo de pedidos, no mediante ajustes manuales");
        }
    }
}
