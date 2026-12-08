package co.com.comercioelectronico.dominio.excepcion;

public class EstadoOperacionInvalidoException extends ReglaNegocioException {

    public EstadoOperacionInvalidoException(String mensaje) {
        super(mensaje);
    }
}
