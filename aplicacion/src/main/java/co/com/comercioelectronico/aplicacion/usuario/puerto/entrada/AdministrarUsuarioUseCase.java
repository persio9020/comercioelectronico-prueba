package co.com.comercioelectronico.aplicacion.usuario.puerto.entrada;

import co.com.comercioelectronico.aplicacion.comun.modelo.Pagina;
import co.com.comercioelectronico.aplicacion.usuario.modelo.*;
import java.util.List;

public interface AdministrarUsuarioUseCase {
    UsuarioResumen consultarPorId(Long actorId, Long usuarioId);
    Pagina<UsuarioResumen> listar(Long actorId, FiltroUsuarios filtro);
    UsuarioResumen actualizar(Long actorId, Long usuarioId, ActualizacionUsuario solicitud);
    UsuarioResumen cambiarEstado(Long actorId, Long usuarioId, String codigoEstado);
    UsuarioResumen asignarRol(Long actorId, Long usuarioId, String nombreRol);
    List<String> consultarMisRoles(Long actorId);
}
