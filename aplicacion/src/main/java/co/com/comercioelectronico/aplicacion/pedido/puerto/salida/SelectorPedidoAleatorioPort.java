package co.com.comercioelectronico.aplicacion.pedido.puerto.salida;

/**
 * Puerto de salida que determina si un pedido recibe el descuento aleatorio.
 * La implementación de infraestructura decide con una probabilidad del 50 %.
 */
@FunctionalInterface
public interface SelectorPedidoAleatorioPort {
    boolean seleccionarPedidoConDescuentoAleatorio();
}
