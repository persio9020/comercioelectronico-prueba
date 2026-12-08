package co.com.comercioelectronico.aplicacion.producto.modelo;

import java.math.BigDecimal;

public record FiltroProductos(String texto, Long categoriaId, Long marcaId, Long estadoId,
                              BigDecimal precioMinimo, BigDecimal precioMaximo,
                              String orden, String direccion, int pagina, int tamano) {
    public FiltroProductos {
        if (pagina < 0) throw new IllegalArgumentException("La página no puede ser negativa");
        if (tamano < 1 || tamano > 100) throw new IllegalArgumentException("El tamaño debe estar entre 1 y 100");
        if (precioMinimo != null && precioMaximo != null && precioMinimo.compareTo(precioMaximo) > 0)
            throw new IllegalArgumentException("El precio mínimo no puede superar el máximo");
    }
}
