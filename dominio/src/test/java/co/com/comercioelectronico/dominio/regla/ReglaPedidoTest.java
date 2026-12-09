package co.com.comercioelectronico.dominio.regla;

import co.com.comercioelectronico.dominio.excepcion.EstadoOperacionInvalidoException;
import co.com.comercioelectronico.dominio.modelo.EstadoOrden;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReglaPedidoTest {

    private final ReglaPedido regla = new ReglaPedido();

    private EstadoOrden estado(String codigo) {
        return EstadoOrden.builder().codigo(codigo).build();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("transiciones")
    void validaTransicionesDePedido(String escenario, String codigoActual,
                                    String codigoDestino, boolean permitida) {
        EstadoOrden actual = estado(codigoActual);
        EstadoOrden destino = estado(codigoDestino);

        if (permitida) {
            assertThatCode(() -> regla.validarTransicion(actual, destino))
                    .doesNotThrowAnyException();
        } else {
            assertThatThrownBy(() -> regla.validarTransicion(actual, destino))
                    .isInstanceOf(EstadoOperacionInvalidoException.class);
        }
    }

    private static Stream<Arguments> transiciones() {
        return Stream.of(
                Arguments.of("permite pendiente a confirmada", "PENDIENTE", "CONFIRMADA", true),
                Arguments.of("permite cancelar pedido pendiente", "PENDIENTE", "CANCELADA", true),
                Arguments.of("permite preparación a completada", "EN_PREPARACION", "COMPLETADA", true),
                Arguments.of("rechaza transición desde completado", "COMPLETADA", "CANCELADA", false),
                Arguments.of("rechaza transición no definida", "PENDIENTE", "COMPLETADA", false)
        );
    }
}
