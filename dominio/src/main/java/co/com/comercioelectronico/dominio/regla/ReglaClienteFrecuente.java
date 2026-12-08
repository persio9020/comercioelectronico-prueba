package co.com.comercioelectronico.dominio.regla;

public class ReglaClienteFrecuente {

    /**
     * El umbral se recibe desde la configuración del sistema;
     * esta regla no consulta directamente la base de datos.
     */
    public boolean esClienteFrecuente(int pedidosCompletados, int minimoPedidosConfigurado) {
        if (pedidosCompletados < 0) {
            throw new IllegalArgumentException("Los pedidos completados no pueden ser negativos");
        }
        if (minimoPedidosConfigurado <= 0) {
            throw new IllegalArgumentException("El mínimo de pedidos debe ser mayor que cero");
        }

        return pedidosCompletados >= minimoPedidosConfigurado;
    }
}
