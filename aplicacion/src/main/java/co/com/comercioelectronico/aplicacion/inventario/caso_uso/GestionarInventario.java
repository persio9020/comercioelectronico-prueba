package co.com.comercioelectronico.aplicacion.inventario.caso_uso;

import co.com.comercioelectronico.aplicacion.comun.puerto.salida.TransaccionPort;
import co.com.comercioelectronico.aplicacion.inventario.modelo.AjusteInventarioSolicitud;
import co.com.comercioelectronico.aplicacion.inventario.puerto.entrada.GestionarInventarioUseCase;
import co.com.comercioelectronico.aplicacion.inventario.puerto.salida.*;
import co.com.comercioelectronico.aplicacion.producto.puerto.salida.ProductoRepositorioPort;
import co.com.comercioelectronico.dominio.enumeracion.TipoMovimientoInventario;
import co.com.comercioelectronico.dominio.excepcion.RecursoNoEncontradoException;
import co.com.comercioelectronico.dominio.modelo.*;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Objects;

public class GestionarInventario implements GestionarInventarioUseCase {
    private final InventarioRepositorioPort inventarios;
    private final MovimientoInventarioRepositorioPort movimientos;
    private final ProductoRepositorioPort productos;
    private final UsuarioResponsablePort usuarios;
    private final TransaccionPort transacciones;

    public GestionarInventario(InventarioRepositorioPort i, MovimientoInventarioRepositorioPort m, ProductoRepositorioPort p, UsuarioResponsablePort u, TransaccionPort t) {
        inventarios = Objects.requireNonNull(i);
        movimientos = Objects.requireNonNull(m);
        productos = Objects.requireNonNull(p);
        usuarios = Objects.requireNonNull(u);
        transacciones = Objects.requireNonNull(t);
    }

    @Override
    public Mono<Inventario> consultarPorProducto(Long id) {
        return inventarios.buscarPorProducto(id).switchIfEmpty(Mono.error(new RecursoNoEncontradoException("No existe inventario para el producto " + id)));
    }

    @Override
    public Mono<Inventario> ajustar(AjusteInventarioSolicitud s) {
        validar(s);
        return transacciones.ejecutar(() -> Mono.zip(productos.buscarPorId(s.productoId()), inventarios.buscarPorProductoParaActualizar(s.productoId()), usuarios.buscarPorId(s.usuarioResponsableId())).flatMap(t -> {
            Producto p = t.getT1();
            Inventario inv = t.getT2();
            Usuario u = t.getT3();
            int fisicoAntes = inv.getStockActual(), reservadoAntes = inv.getStockReservado(), delta = s.cantidad();
            switch (s.tipoMovimiento()) {
                case ENTRADA, AJUSTE_POSITIVO -> inv.setStockActual(Math.addExact(fisicoAntes, delta));
                case SALIDA, AJUSTE_NEGATIVO -> {
                    if (fisicoAntes - delta < reservadoAntes)
                        return Mono.error(new IllegalArgumentException("La salida no puede reducir el stock por debajo de las unidades reservadas"));
                    inv.setStockActual(fisicoAntes - delta);
                }
                default -> {
                    return Mono.error(new IllegalArgumentException("El tipo de movimiento no corresponde a un ajuste manual"));
                }
            }
            inv.setFechaActualizacion(LocalDateTime.now());
            int fisicoDespues = inv.getStockActual();
            MovimientoInventario mov = MovimientoInventario.builder().producto(p).usuarioResponsable(u).tipoMovimiento(s.tipoMovimiento()).cantidad(delta).stockFisicoAnterior(fisicoAntes).stockFisicoPosterior(fisicoDespues).stockReservadoAnterior(reservadoAntes).stockReservadoPosterior(reservadoAntes).motivo(s.motivo()).fechaMovimiento(LocalDateTime.now()).build();
            return inventarios.guardar(inv).then(movimientos.guardar(mov)).thenReturn(inv);
        }));
    }

    private void validar(AjusteInventarioSolicitud s) {
        Objects.requireNonNull(s, "La solicitud es obligatoria");
        Objects.requireNonNull(s.productoId(), "El producto es obligatorio");
        Objects.requireNonNull(s.usuarioResponsableId(), "El usuario responsable es obligatorio");
        Objects.requireNonNull(s.tipoMovimiento(), "El tipo de movimiento es obligatorio");
        if (s.cantidad() == null || s.cantidad() <= 0)
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
    }
}
