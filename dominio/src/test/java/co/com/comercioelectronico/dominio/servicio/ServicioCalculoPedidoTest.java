package co.com.comercioelectronico.dominio.servicio;

import co.com.comercioelectronico.dominio.valor.Dinero;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ServicioCalculoPedidoTest {

    private final ServicioCalculoPedido servicio = new ServicioCalculoPedido();

    @Test
    void debeCalcularTotalConDescuentoPromocional() {
        Dinero total = servicio.calcularTotal(
                Dinero.pesosColombianos(new BigDecimal("100000")),
                true, false, false);

        assertThat(total.getValor()).isEqualByComparingTo("90000.00");
    }

    @Test
    void debeCalcularTotalConDescuentoAleatorioYClienteFrecuente() {
        Dinero total = servicio.calcularTotal(
                Dinero.pesosColombianos(new BigDecimal("100000")),
                true, true, true);

        assertThat(total.getValor()).isEqualByComparingTo("47500.00");
    }

    @Test
    void debeMantenerSubtotalFueraDelPeriodoPromocional() {
        Dinero total = servicio.calcularTotal(
                Dinero.pesosColombianos(new BigDecimal("100000")),
                false, true, true);

        assertThat(total.getValor()).isEqualByComparingTo("100000.00");
    }
}
