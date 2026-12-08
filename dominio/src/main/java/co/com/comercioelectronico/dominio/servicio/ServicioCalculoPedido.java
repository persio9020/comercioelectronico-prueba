package co.com.comercioelectronico.dominio.servicio;

import co.com.comercioelectronico.dominio.regla.ReglaDescuento;
import co.com.comercioelectronico.dominio.valor.Dinero;

import java.util.Objects;

/**
 * Servicio de dominio encargado de calcular descuentos y total de un pedido.
 * Recibe el subtotal y las condiciones ya determinadas por la capa de aplicación.
 */
public class ServicioCalculoPedido {

    private final ReglaDescuento reglaDescuento;

    public ServicioCalculoPedido() {
        this(new ReglaDescuento());
    }

    public ServicioCalculoPedido(ReglaDescuento reglaDescuento) {
        this.reglaDescuento = Objects.requireNonNull(
                reglaDescuento, "La regla de descuento es obligatoria");
    }

    public Dinero calcularDescuento(
            Dinero subtotal,
            boolean dentroPeriodoPromocional,
            boolean pedidoAleatorio,
            boolean clienteFrecuente) {

        return reglaDescuento.calcularDescuento(
                subtotal,
                dentroPeriodoPromocional,
                pedidoAleatorio,
                clienteFrecuente);
    }

    public Dinero calcularTotal(
            Dinero subtotal,
            boolean dentroPeriodoPromocional,
            boolean pedidoAleatorio,
            boolean clienteFrecuente) {

        Objects.requireNonNull(subtotal, "El subtotal es obligatorio");

        Dinero descuento = calcularDescuento(
                subtotal,
                dentroPeriodoPromocional,
                pedidoAleatorio,
                clienteFrecuente);

        return subtotal.restar(descuento);
    }
}
