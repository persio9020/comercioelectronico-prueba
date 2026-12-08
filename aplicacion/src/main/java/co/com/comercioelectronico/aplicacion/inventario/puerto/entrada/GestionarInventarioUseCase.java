package co.com.comercioelectronico.aplicacion.inventario.puerto.entrada;

import co.com.comercioelectronico.aplicacion.inventario.modelo.AjusteInventarioSolicitud;
import co.com.comercioelectronico.dominio.modelo.Inventario;
import co.com.comercioelectronico.dominio.modelo.MovimientoInventario;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface GestionarInventarioUseCase {
    Mono<Inventario> consultarPorProducto(Long productoId);

    Mono<Inventario> ajustar(AjusteInventarioSolicitud solicitud);

    Flux<MovimientoInventario> listarMovimientos(Long productoId);
}
