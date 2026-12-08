package co.com.comercioelectronico.aplicacion.usuario.puerto.salida;

import co.com.comercioelectronico.dominio.modelo.Rol;
import java.util.Optional;

public interface RolRepositorioPort {
    Optional<Rol> buscarPorNombre(String nombre);
}
