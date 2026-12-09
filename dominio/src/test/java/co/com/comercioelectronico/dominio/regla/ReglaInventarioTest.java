package co.com.comercioelectronico.dominio.regla;

import co.com.comercioelectronico.dominio.excepcion.StockInsuficienteException;
import co.com.comercioelectronico.dominio.modelo.Inventario;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThatCode;

class ReglaInventarioTest {

    private final ReglaInventario regla = new ReglaInventario();

    @Test
    void debeCalcularStockDisponibleRestandoReservas() {
        Inventario inventario = Inventario.builder()
                .stockActual(20)
                .stockReservado(5)
                .build();

        assertThat(regla.calcularStockDisponible(inventario)).isEqualTo(15);
    }

    @Test
    void debePermitirSolicitudIgualAlStockDisponible() {
        Inventario inventario = Inventario.builder()
                .stockActual(20)
                .stockReservado(5)
                .build();

        assertThatCode(() -> regla.validarDisponibilidad(inventario, 15))
                .doesNotThrowAnyException();
    }

    @Test
    void debeLanzarExcepcionCuandoNoHayStockSuficiente() {
        Inventario inventario = Inventario.builder()
                .stockActual(20)
                .stockReservado(5)
                .build();

        assertThatThrownBy(() -> regla.validarDisponibilidad(inventario, 16))
                .isInstanceOf(StockInsuficienteException.class);
    }

    @Test
    void debeRechazarCantidadSolicitadaNoPositiva() {
        Inventario inventario = Inventario.builder()
                .stockActual(20)
                .stockReservado(0)
                .build();

        assertThatThrownBy(() -> regla.validarDisponibilidad(inventario, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void debeRechazarInventarioInconsistente() {
        Inventario inventario = Inventario.builder()
                .stockActual(5)
                .stockReservado(6)
                .build();

        assertThatThrownBy(() -> regla.calcularStockDisponible(inventario))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
