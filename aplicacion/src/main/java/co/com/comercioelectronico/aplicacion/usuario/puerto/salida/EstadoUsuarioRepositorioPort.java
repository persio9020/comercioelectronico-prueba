package co.com.comercioelectronico.aplicacion.usuario.puerto.salida;

import co.com.comercioelectronico.dominio.modelo.EstadoUsuario;
import java.util.Optional;

public interface EstadoUsuarioRepositorioPort {
    Optional<EstadoUsuario> buscarPorCodigo(String codigo);
}
