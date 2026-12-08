package co.com.comercioelectronico.dominio.regla;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReglaClienteFrecuenteTest {

    private final ReglaClienteFrecuente regla = new ReglaClienteFrecuente();

    @Test
    void debeConsiderarFrecuenteAlClienteQueAlcanzaElMinimo() {
        assertThat(regla.esClienteFrecuente(5, 5)).isTrue();
    }

    @Test
    void noDebeConsiderarFrecuenteAlClienteQueNoAlcanzaElMinimo() {
        assertThat(regla.esClienteFrecuente(4, 5)).isFalse();
    }

    @Test
    void debeRechazarCantidadDePedidosNegativa() {
        assertThatThrownBy(() -> regla.esClienteFrecuente(-1, 5))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void debeRechazarMinimoDePedidosNoPositivo() {
        assertThatThrownBy(() -> regla.esClienteFrecuente(5, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
