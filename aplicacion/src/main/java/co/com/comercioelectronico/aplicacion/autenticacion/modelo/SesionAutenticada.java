package co.com.comercioelectronico.aplicacion.autenticacion.modelo;

import java.util.List;

public record SesionAutenticada(Long usuarioId, String nombre, String correoElectronico,
                                List<String> roles, String token, long expiraEnSegundos) {
    public SesionAutenticada {
        roles = roles == null ? List.of() : List.copyOf(roles);
    }
}
