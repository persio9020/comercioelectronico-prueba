package co.com.comercioelectronico.aplicacion.usuario.modelo;

public record FiltroUsuarios(String texto, String codigoEstado, int pagina, int tamano) {
    public FiltroUsuarios {
        if (pagina < 0) throw new IllegalArgumentException("La página no puede ser negativa.");
        if (tamano <= 0) throw new IllegalArgumentException("El tamaño debe ser mayor que cero.");
    }
}
