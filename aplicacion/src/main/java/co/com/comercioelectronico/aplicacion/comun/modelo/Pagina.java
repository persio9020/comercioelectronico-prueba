package co.com.comercioelectronico.aplicacion.comun.modelo;

import java.util.List;

public record Pagina<T>(List<T> contenido, int pagina, int tamano, long totalElementos) {
    public Pagina {
        contenido = List.copyOf(contenido);
        if (pagina < 0) throw new IllegalArgumentException("La página no puede ser negativa.");
        if (tamano <= 0) throw new IllegalArgumentException("El tamaño debe ser mayor que cero.");
        if (totalElementos < 0) throw new IllegalArgumentException("El total no puede ser negativo.");
    }
}
