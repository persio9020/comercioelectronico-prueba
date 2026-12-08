package co.com.comercioelectronico.dominio.regla;

import co.com.comercioelectronico.dominio.excepcion.StockInsuficienteException;
import co.com.comercioelectronico.dominio.modelo.Inventario;

import java.util.Objects;

public class ReglaInventario {

    public int calcularStockDisponible(Inventario inventario) {
        Objects.requireNonNull(inventario, "El inventario es obligatorio");

        Integer stockActual = inventario.getStockActual();
        Integer stockReservado = inventario.getStockReservado();

        if (stockActual == null || stockReservado == null) {
            throw new IllegalArgumentException("El stock actual y reservado son obligatorios");
        }
        if (stockActual < 0 || stockReservado < 0 || stockReservado > stockActual) {
            throw new IllegalArgumentException("Los valores de inventario no son consistentes");
        }

        return stockActual - stockReservado;
    }

    public void validarDisponibilidad(Inventario inventario, int cantidadSolicitada) {
        if (cantidadSolicitada <= 0) {
            throw new IllegalArgumentException("La cantidad solicitada debe ser mayor que cero");
        }

        int disponible = calcularStockDisponible(inventario);
        if (cantidadSolicitada > disponible) {
            throw new StockInsuficienteException(
                    "Stock insuficiente. Disponible: " + disponible
                            + ", solicitado: " + cantidadSolicitada);
        }
    }
}
