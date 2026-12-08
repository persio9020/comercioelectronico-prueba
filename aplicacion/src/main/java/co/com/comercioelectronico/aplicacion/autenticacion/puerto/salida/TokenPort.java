package co.com.comercioelectronico.aplicacion.autenticacion.puerto.salida;

import java.util.List;

public interface TokenPort {
    TokenGenerado generar(Long usuarioId, String correoElectronico, List<String> roles);

    record TokenGenerado(String valor, long expiraEnSegundos) {}
}
