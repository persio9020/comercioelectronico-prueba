package co.com.comercioelectronico.aplicacion.pedido.caso_uso;

import co.com.comercioelectronico.aplicacion.pedido.modelo.CrearPedidoSolicitud;
import co.com.comercioelectronico.aplicacion.pedido.puerto.entrada.GestionarPedidoUseCase;
import co.com.comercioelectronico.aplicacion.pedido.puerto.salida.PedidoRepositorioPort;
import co.com.comercioelectronico.dominio.modelo.Orden;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Objects;

public class GestionarPedido implements GestionarPedidoUseCase {
    private final PedidoRepositorioPort pedidos;

    public GestionarPedido(PedidoRepositorioPort pedidos) {
        this.pedidos = Objects.requireNonNull(pedidos);
    }

    public Mono<Orden> crear(Long clienteId, CrearPedidoSolicitud s) {
        if (clienteId == null || clienteId <= 0) return Mono.error(new IllegalArgumentException("Cliente inválido"));
        if (s == null || s.productos() == null || s.productos().isEmpty())
            return Mono.error(new IllegalArgumentException("El pedido debe incluir productos"));
        if (s.destinatario() == null || s.destinatario().isBlank() || s.direccion() == null || s.direccion().isBlank() || s.ciudad() == null || s.ciudad().isBlank() || s.departamento() == null || s.departamento().isBlank())
            return Mono.error(new IllegalArgumentException("Los datos de entrega son obligatorios"));
        if (s.productos().stream().anyMatch(x -> x == null || x.productoId() == null || x.productoId() <= 0 || x.cantidad() == null || x.cantidad() <= 0))
            return Mono.error(new IllegalArgumentException("Cada producto debe tener identificador y cantidad positiva"));
        long distintos = s.productos().stream().map(CrearPedidoSolicitud.LineaPedidoSolicitud::productoId).distinct().count();
        if (distintos != s.productos().size())
            return Mono.error(new IllegalArgumentException("No repitas productos en el mismo pedido; consolida sus cantidades"));
        return pedidos.crear(clienteId, s);
    }

    public Mono<Orden> consultar(Long id, Long actor, boolean admin) {
        return pedidos.consultar(id, actor, admin);
    }

    public Flux<Orden> listar(Long actor, boolean admin) {
        return pedidos.listar(actor, admin);
    }

    public Mono<Orden> confirmar(Long id, Long actor, boolean admin) {
        return pedidos.confirmar(id, actor, admin);
    }

    public Mono<Orden> cancelar(Long id, Long actor, boolean admin) {
        return pedidos.cancelar(id, actor, admin);
    }

    public Mono<Orden> preparar(Long id, Long actor, boolean admin) {
        return pedidos.preparar(id, actor, admin);
    }

    public Mono<Orden> completar(Long id, Long actor, boolean admin) {
        return pedidos.completar(id, actor, admin);
    }
}
