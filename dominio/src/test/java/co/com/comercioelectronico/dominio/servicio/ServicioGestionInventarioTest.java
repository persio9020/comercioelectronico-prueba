package co.com.comercioelectronico.dominio.servicio;

import co.com.comercioelectronico.dominio.excepcion.StockInsuficienteException;
import co.com.comercioelectronico.dominio.modelo.Inventario;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ServicioGestionInventarioTest {

    private final ServicioGestionInventario servicio = new ServicioGestionInventario();

    private Inventario inventarioInicial() {
        return Inventario.builder()
                .stockActual(20)
                .stockReservado(0)
                .build();
    }

    @Test
    void debeReservarUnidadesSinModificarStockFisico() {
        Inventario inventario = inventarioInicial();

        servicio.reservar(inventario, 5);

        assertThat(inventario.getStockActual()).isEqualTo(20);
        assertThat(inventario.getStockReservado()).isEqualTo(5);
    }

    @Test
    void debeRechazarReservaSuperiorAlStockDisponible() {
        Inventario inventario = inventarioInicial();

        assertThatThrownBy(() -> servicio.reservar(inventario, 21))
                .isInstanceOf(StockInsuficienteException.class);
    }

    @Test
    void debeConfirmarSalidaDescontandoStockYReserva() {
        Inventario inventario = Inventario.builder()
                .stockActual(20)
                .stockReservado(5)
                .build();

        servicio.confirmarSalida(inventario, 5);

        assertThat(inventario.getStockActual()).isEqualTo(15);
        assertThat(inventario.getStockReservado()).isZero();
    }

    @Test
    void debeLiberarReservaSinModificarStockFisico() {
        Inventario inventario = Inventario.builder()
                .stockActual(20)
                .stockReservado(5)
                .build();

        servicio.liberarReserva(inventario, 3);

        assertThat(inventario.getStockActual()).isEqualTo(20);
        assertThat(inventario.getStockReservado()).isEqualTo(2);
    }

    @Test
    void debeRechazarLiberacionSuperiorALaReserva() {
        Inventario inventario = Inventario.builder()
                .stockActual(20)
                .stockReservado(2)
                .build();

        assertThatThrownBy(() -> servicio.liberarReserva(inventario, 3))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
