package co.com.comercioelectronico.aplicacion.usuario.puerto.salida;

import co.com.comercioelectronico.dominio.modelo.Usuario;
import co.com.comercioelectronico.aplicacion.comun.modelo.Pagina;
import co.com.comercioelectronico.aplicacion.usuario.modelo.FiltroUsuarios;
import java.util.Optional;

public interface UsuarioRepositorioPort {
    boolean existePorCorreo(String correoElectronico);
    Optional<Usuario> buscarPorId(Long id);
    Optional<Usuario> buscarPorCorreo(String correoElectronico);
    Usuario guardar(Usuario usuario);
    Pagina<Usuario> listar(FiltroUsuarios filtro);
}
