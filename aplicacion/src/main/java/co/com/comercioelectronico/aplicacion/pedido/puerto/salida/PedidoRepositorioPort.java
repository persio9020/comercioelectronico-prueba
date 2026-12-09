package co.com.comercioelectronico.aplicacion.pedido.puerto.salida;
import co.com.comercioelectronico.aplicacion.pedido.modelo.CrearPedidoSolicitud;
import co.com.comercioelectronico.dominio.modelo.Orden;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
public interface PedidoRepositorioPort {
 Mono<Orden> crear(Long clienteId, CrearPedidoSolicitud solicitud);
 Mono<Orden> consultar(Long ordenId, Long solicitanteId, boolean administrador);
 Flux<Orden> listar(Long solicitanteId, boolean administrador);
 Mono<Orden> confirmar(Long ordenId, Long actorId, boolean administrador);
 Mono<Orden> cancelar(Long ordenId, Long actorId, boolean administrador);
 Mono<Orden> preparar(Long ordenId, Long actorId, boolean administrador);
 Mono<Orden> completar(Long ordenId, Long actorId, boolean administrador);
}
