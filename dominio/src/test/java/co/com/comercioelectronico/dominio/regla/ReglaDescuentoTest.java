package co.com.comercioelectronico.dominio.regla;

import co.com.comercioelectronico.dominio.valor.Dinero;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ReglaDescuentoTest {

    private final ReglaDescuento regla = new ReglaDescuento();

    @Test
    void debeAplicarDescuentoPromocionalDelDiezPorCiento() {
        Dinero descuento = regla.calcularDescuento(
                Dinero.pesosColombianos(new BigDecimal("100000")),
                true, false, false);

        assertThat(descuento.getValor()).isEqualByComparingTo("10000.00");
    }

    @Test
    void debeReemplazarDescuentoPromocionalPorDescuentoAleatorioDelCincuentaPorCiento() {
        Dinero descuento = regla.calcularDescuento(
                Dinero.pesosColombianos(new BigDecimal("100000")),
                true, true, false);

        assertThat(descuento.getValor()).isEqualByComparingTo("50000.00");
    }

    @Test
    void debeAplicarDescuentoFrecuenteSobreSubtotalRestante() {
        Dinero descuento = regla.calcularDescuento(
                Dinero.pesosColombianos(new BigDecimal("100000")),
                true, false, true);

        assertThat(descuento.getValor()).isEqualByComparingTo("14500.00");
    }

    @Test
    void debeAplicarDescuentoFrecuenteSobreSubtotalRestanteCuandoPedidoEsAleatorio() {
        Dinero descuento = regla.calcularDescuento(
                Dinero.pesosColombianos(new BigDecimal("100000")),
                true, true, true);

        assertThat(descuento.getValor()).isEqualByComparingTo("52500.00");
    }

    @Test
    void noDebeAplicarDescuentosFueraDelPeriodoPromocional() {
        Dinero descuento = regla.calcularDescuento(
                Dinero.pesosColombianos(new BigDecimal("100000")),
                false, true, true);

        assertThat(descuento.getValor()).isEqualByComparingTo("0.00");
    }
}
