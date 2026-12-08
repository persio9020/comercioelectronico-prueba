package co.com.comercioelectronico.aplicacion.usuario.mapeador;

import co.com.comercioelectronico.dominio.modelo.Rol;
import co.com.comercioelectronico.dominio.modelo.Usuario;
import co.com.comercioelectronico.aplicacion.usuario.modelo.UsuarioResumen;
import java.util.List;

public class MapeadorUsuario {
    private MapeadorUsuario() {}

    public static UsuarioResumen aResumen(Usuario usuario) {
        List<String> roles = usuario.getRoles() == null
                ? List.of()
                : usuario.getRoles().stream().map(Rol::getNombre).toList();

        return new UsuarioResumen(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getCorreoElectronico(),
                usuario.getEstado() == null ? null : usuario.getEstado().getCodigo(),
                roles,
                usuario.getFechaCreacion()
        );
    }
}
