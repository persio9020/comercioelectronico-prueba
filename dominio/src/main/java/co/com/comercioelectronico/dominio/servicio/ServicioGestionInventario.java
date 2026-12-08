package co.com.comercioelectronico.dominio.servicio;

import co.com.comercioelectronico.dominio.excepcion.StockInsuficienteException;
import co.com.comercioelectronico.dominio.modelo.Inventario;
import co.com.comercioelectronico.dominio.regla.ReglaInventario;

import java.util.Objects;

/**
 * Coordina las operaciones de reserva, confirmación y liberación de inventario.
 * La persistencia transaccional y el control de concurrencia corresponden
 * a los adaptadores de infraestructura.
 */
public class ServicioGestionInventario {

    private final ReglaInventario reglaInventario;

    public ServicioGestionInventario() {
        this(new ReglaInventario());
    }

    public ServicioGestionInventario(ReglaInventario reglaInventario) {
        this.reglaInventario = Objects.requireNonNull(
                reglaInventario, "La regla de inventario es obligatoria");
    }

    /**
     * Reserva unidades sin descontarlas todavía del stock físico.
     */
    public void reservar(Inventario inventario, int cantidad) {
        Objects.requireNonNull(inventario, "El inventario es obligatorio");
        reglaInventario.validarDisponibilidad(inventario, cantidad);

        inventario.setStockReservado(
                Math.addExact(inventario.getStockReservado(), cantidad));
    }

    /**
     * Confirma la salida física: descuenta del stock actual y libera la reserva.
     */
    public void confirmarSalida(Inventario inventario, int cantidad) {
        validarInventarioYCantidad(inventario, cantidad);

        Integer stockActual = inventario.getStockActual();
        Integer stockReservado = inventario.getStockReservado();

        if (stockActual == null || stockReservado == null
                || stockReservado < cantidad || stockActual < cantidad) {
            throw new StockInsuficienteException(
                    "No existe una reserva suficiente para confirmar la salida");
        }

        inventario.setStockActual(stockActual - cantidad);
        inventario.setStockReservado(stockReservado - cantidad);
    }

    /**
     * Libera unidades reservadas cuando el pedido se cancela.
     */
    public void liberarReserva(Inventario inventario, int cantidad) {
        validarInventarioYCantidad(inventario, cantidad);

        Integer stockReservado = inventario.getStockReservado();
        if (stockReservado == null || stockReservado < cantidad) {
            throw new IllegalArgumentException(
                    "La cantidad a liberar supera el stock reservado");
        }

        inventario.setStockReservado(stockReservado - cantidad);
    }

    private void validarInventarioYCantidad(Inventario inventario, int cantidad) {
        Objects.requireNonNull(inventario, "El inventario es obligatorio");

        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
    }
}
