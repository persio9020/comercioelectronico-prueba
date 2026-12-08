package co.com.comercioelectronico.aplicacion.inventario.puerto.entrada;

import co.com.comercioelectronico.aplicacion.inventario.modelo.AjusteInventarioSolicitud;
import co.com.comercioelectronico.dominio.modelo.Inventario;
import reactor.core.publisher.Mono;

public interface GestionarInventarioUseCase {
    Mono<Inventario> consultarPorProducto(Long productoId);

    Mono<Inventario> ajustar(AjusteInventarioSolicitud solicitud);
}
