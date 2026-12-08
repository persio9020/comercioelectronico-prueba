package co.com.comercioelectronico.dominio.regla;

import co.com.comercioelectronico.dominio.enumeracion.TipoDescuento;
import co.com.comercioelectronico.dominio.valor.Dinero;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Calcula los descuentos permitidos por las reglas del comercio.
 * Todos los descuentos requieren que el pedido esté dentro del periodo promocional.
 */
public class ReglaDescuento {

    private static final BigDecimal DESCUENTO_PROMOCIONAL = new BigDecimal("0.10");
    private static final BigDecimal DESCUENTO_PEDIDO_ALEATORIO = new BigDecimal("0.50");
    private static final BigDecimal DESCUENTO_CLIENTE_FRECUENTE = new BigDecimal("0.05");

    public Dinero calcularDescuento(
            Dinero subtotal,
            boolean dentroPeriodoPromocional,
            boolean pedidoAleatorio,
            boolean clienteFrecuente) {

        Objects.requireNonNull(subtotal, "El subtotal es obligatorio");

        Dinero descuentoTotal = new Dinero(BigDecimal.ZERO, subtotal.getMoneda());

        if (!dentroPeriodoPromocional) {
            return descuentoTotal;
        }

        BigDecimal porcentajePrincipal = pedidoAleatorio
                ? DESCUENTO_PEDIDO_ALEATORIO
                : DESCUENTO_PROMOCIONAL;

        Dinero descuentoPrincipal = subtotal.multiplicar(porcentajePrincipal);
        Dinero subtotalRestante = subtotal.restar(descuentoPrincipal);

        descuentoTotal = descuentoTotal.sumar(descuentoPrincipal);

        if (clienteFrecuente) {
            Dinero descuentoFrecuente = subtotalRestante.multiplicar(DESCUENTO_CLIENTE_FRECUENTE);
            descuentoTotal = descuentoTotal.sumar(descuentoFrecuente);
        }

        return descuentoTotal;
    }

    public TipoDescuento determinarTipoPrincipal(boolean pedidoAleatorio) {
        return pedidoAleatorio
                ? TipoDescuento.PEDIDO_ALEATORIO
                : TipoDescuento.PROMOCIONAL;
    }
}
