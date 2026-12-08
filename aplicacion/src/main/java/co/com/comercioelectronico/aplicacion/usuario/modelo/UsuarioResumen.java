package co.com.comercioelectronico.aplicacion.usuario.modelo;

import java.time.LocalDateTime;
import java.util.List;

public record UsuarioResumen(Long id, String nombre, String apellido, String correoElectronico,
                             String codigoEstado, List<String> roles,
                             LocalDateTime fechaCreacion) {
    public UsuarioResumen {
        roles = roles == null ? List.of() : List.copyOf(roles);
    }
}
