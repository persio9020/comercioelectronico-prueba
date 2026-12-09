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
        assertThatCode(() -> regla.validarTransicion(estado("PENDIENTE"), estado("CONFIRMADA")))
                .doesNotThrowAnyException();
    }

    @Test
    void debePermitirCancelarPedidoPendiente() {
        assertThatCode(() -> regla.validarTransicion(estado("PENDIENTE"), estado("CANCELADA")))
                .doesNotThrowAnyException();
    }

    @Test
    void debePermitirTransicionDePreparacionACompletada() {
        assertThatCode(() -> regla.validarTransicion(estado("EN_PREPARACION"), estado("COMPLETADA")))
                .doesNotThrowAnyException();
    }

    @Test
    void debeRechazarTransicionDesdePedidoCompletado() {
        assertThatThrownBy(() ->
                regla.validarTransicion(estado("COMPLETADA"), estado("CANCELADA")))
                .isInstanceOf(EstadoOperacionInvalidoException.class);
    }

    @Test
    void debeRechazarTransicionNoDefinida() {
        assertThatThrownBy(() ->
                regla.validarTransicion(estado("PENDIENTE"), estado("COMPLETADA")))
                .isInstanceOf(EstadoOperacionInvalidoException.class);
    }
}
