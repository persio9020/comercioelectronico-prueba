package co.com.comercioelectronico.dominio.excepcion;

public class DescuentoNoAplicableException extends ReglaNegocioException {

    public DescuentoNoAplicableException(String mensaje) {
        super(mensaje);
    }
}
