package co.com.comercioelectronico.aplicacion.pedido.puerto.entrada;

import co.com.comercioelectronico.aplicacion.pedido.modelo.CrearPedidoSolicitud;
import co.com.comercioelectronico.dominio.modelo.Orden;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface GestionarPedidoUseCase {
    Mono<Orden> crear(Long clienteId, CrearPedidoSolicitud solicitud);

    Mono<Orden> consultar(Long id, Long actorId, boolean administrador);

    Flux<Orden> listar(Long actorId, boolean administrador);

    Mono<Orden> confirmar(Long id, Long actorId, boolean administrador);

    Mono<Orden> cancelar(Long id, Long actorId, boolean administrador);

    Mono<Orden> preparar(Long id,Long actor,boolean admin);

    Mono<Orden> completar(Long id, Long actorId, boolean administrador);
}
