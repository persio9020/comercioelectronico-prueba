package co.com.comercioelectronico.aplicacion.inventario.puerto.salida;

import co.com.comercioelectronico.dominio.modelo.MovimientoInventario;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface MovimientoInventarioRepositorioPort {
    Mono<MovimientoInventario> guardar(MovimientoInventario movimiento);

    Flux<MovimientoInventario> listarPorProducto(Long productoId);
}
