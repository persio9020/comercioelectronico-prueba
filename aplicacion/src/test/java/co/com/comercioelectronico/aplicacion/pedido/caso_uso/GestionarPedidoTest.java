package co.com.comercioelectronico.aplicacion.pedido.caso_uso;

import co.com.comercioelectronico.aplicacion.pedido.modelo.CrearPedidoSolicitud;
import co.com.comercioelectronico.aplicacion.pedido.puerto.salida.PedidoRepositorioPort;
import co.com.comercioelectronico.dominio.modelo.Orden;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GestionarPedidoTest {

    private RepositorioPedidoFalso repositorio;
    private GestionarPedido casoUso;

    @BeforeEach
    void setUp() {
        repositorio = new RepositorioPedidoFalso();
        casoUso = new GestionarPedido(repositorio);
    }

    @Test
    void debeCrearPedidoCuandoLaSolicitudEsValida() {
        CrearPedidoSolicitud solicitud = solicitudValida();

        StepVerifier.create(casoUso.crear(10L, solicitud))
                .verifyComplete();

        assertTrue(repositorio.crearFueInvocado);
        assertEquals(10L, repositorio.clienteIdRecibido);
        assertSame(solicitud, repositorio.solicitudRecibida);
    }

    @Test
    void debeRechazarClienteNulo() {
        verificarError(() -> casoUso.crear(null, solicitudValida()));
    }

    @Test
    void debeRechazarClienteConIdentificadorNoPositivo() {
        verificarError(() -> casoUso.crear(0L, solicitudValida()));
    }

    @Test
    void debeRechazarSolicitudNula() {
        verificarError(() -> casoUso.crear(10L, null));
    }

    @Test
    void debeRechazarPedidoSinProductos() {
        CrearPedidoSolicitud solicitud = new CrearPedidoSolicitud(
                "Cliente", "3001234567", "Calle 10", null,
                "Bogotá", "Cundinamarca", "110111", "Colombia", List.of());

        verificarError(() -> casoUso.crear(10L, solicitud));
    }

    @Test
    void debeRechazarDatosDeEntregaObligatoriosIncompletos() {
        CrearPedidoSolicitud solicitud = new CrearPedidoSolicitud(
                " ", "3001234567", "Calle 10", null,
                "Bogotá", "Cundinamarca", "110111", "Colombia",
                List.of(new CrearPedidoSolicitud.LineaPedidoSolicitud(1L, 1)));

        verificarError(() -> casoUso.crear(10L, solicitud));
    }

    @Test
    void debeRechazarProductoConIdentificadorInvalido() {
        CrearPedidoSolicitud solicitud = new CrearPedidoSolicitud(
                "Cliente", null, "Calle 10", null,
                "Bogotá", "Cundinamarca", "110111", "Colombia",
                List.of(new CrearPedidoSolicitud.LineaPedidoSolicitud(0L, 1)));

        verificarError(() -> casoUso.crear(10L, solicitud));
    }

    @Test
    void debeRechazarCantidadNulaOCero() {
        CrearPedidoSolicitud solicitud = new CrearPedidoSolicitud(
                "Cliente", null, "Calle 10", null,
                "Bogotá", "Cundinamarca", "110111", "Colombia",
                List.of(new CrearPedidoSolicitud.LineaPedidoSolicitud(1L, 0)));

        verificarError(() -> casoUso.crear(10L, solicitud));
    }

    @Test
    void debeRechazarProductosDuplicadosEnLaMismaSolicitud() {
        CrearPedidoSolicitud solicitud = new CrearPedidoSolicitud(
                "Cliente", null, "Calle 10", null,
                "Bogotá", "Cundinamarca", "110111", "Colombia",
                List.of(
                        new CrearPedidoSolicitud.LineaPedidoSolicitud(1L, 1),
                        new CrearPedidoSolicitud.LineaPedidoSolicitud(1L, 2)));

        verificarError(() -> casoUso.crear(10L, solicitud));
    }

    private void verificarError(java.util.function.Supplier<Mono<Orden>> operacion) {
        StepVerifier.create(operacion.get())
                .expectError(IllegalArgumentException.class)
                .verify();

        assertFalse(repositorio.crearFueInvocado,
                "El repositorio no debe invocarse cuando la solicitud es inválida");
    }

    private CrearPedidoSolicitud solicitudValida() {
        return new CrearPedidoSolicitud(
                "Cliente Prueba", "3001234567", "Calle 10 # 20-30",
                "Apto 301", "Bogotá", "Cundinamarca", "110111", "Colombia",
                List.of(new CrearPedidoSolicitud.LineaPedidoSolicitud(1L, 2)));
    }

    private static class RepositorioPedidoFalso implements PedidoRepositorioPort {
        private boolean crearFueInvocado;
        private Long clienteIdRecibido;
        private CrearPedidoSolicitud solicitudRecibida;

        @Override
        public Mono<Orden> crear(Long clienteId, CrearPedidoSolicitud solicitud) {
            crearFueInvocado = true;
            clienteIdRecibido = clienteId;
            solicitudRecibida = solicitud;
            return Mono.empty();
        }

        @Override public Mono<Orden> consultar(Long ordenId, Long solicitanteId, boolean administrador) { return Mono.empty(); }
        @Override public Flux<Orden> listar(Long solicitanteId, boolean administrador) { return Flux.empty(); }
        @Override public Mono<Orden> confirmar(Long ordenId, Long actorId, boolean administrador) { return Mono.empty(); }
        @Override public Mono<Orden> cancelar(Long ordenId, Long actorId, boolean administrador) { return Mono.empty(); }
        @Override public Mono<Orden> preparar(Long ordenId, Long actorId, boolean administrador) { return Mono.empty(); }
        @Override public Mono<Orden> completar(Long ordenId, Long actorId, boolean administrador) { return Mono.empty(); }
    }
}
