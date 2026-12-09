package co.com.comercioelectronico.dominio.regla;

import co.com.comercioelectronico.dominio.excepcion.EstadoOperacionInvalidoException;
import co.com.comercioelectronico.dominio.modelo.EstadoOrden;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThatCode;

class ReglaPedidoTest {

    private final ReglaPedido regla = new ReglaPedido();

    private EstadoOrden estado(String codigo) {
        return EstadoOrden.builder().codigo(codigo).build();
    }

    @Test
    void debePermitirTransicionDePendienteAConfirmada() {
        EstadoOrden actual = estado("PENDIENTE");
        EstadoOrden destino = estado("CONFIRMADA");
        assertThatCode(() -> regla.validarTransicion(actual, destino))
                .doesNotThrowAnyException();
    }

    @Test
    void debePermitirCancelarPedidoPendiente() {
        EstadoOrden actual = estado("PENDIENTE");
        EstadoOrden destino = estado("CANCELADA");
        assertThatCode(() -> regla.validarTransicion(actual, destino))
                .doesNotThrowAnyException();
    }

    @Test
    void debePermitirTransicionDePreparacionACompletada() {
        EstadoOrden actual = estado("EN_PREPARACION");
        EstadoOrden destino = estado("COMPLETADA");
        assertThatCode(() -> regla.validarTransicion(actual, destino))
                .doesNotThrowAnyException();
    }

    @Test
    void debeRechazarTransicionDesdePedidoCompletado() {
        EstadoOrden actual = estado("COMPLETADA");
        EstadoOrden destino = estado("CANCELADA");
        assertThatThrownBy(() -> regla.validarTransicion(actual, destino))
                .isInstanceOf(EstadoOperacionInvalidoException.class);
    }

    @Test
    void debeRechazarTransicionNoDefinida() {
        EstadoOrden actual = estado("PENDIENTE");
        EstadoOrden destino = estado("COMPLETADA");
        assertThatThrownBy(() -> regla.validarTransicion(actual, destino))
                .isInstanceOf(EstadoOperacionInvalidoException.class);
    }
}
