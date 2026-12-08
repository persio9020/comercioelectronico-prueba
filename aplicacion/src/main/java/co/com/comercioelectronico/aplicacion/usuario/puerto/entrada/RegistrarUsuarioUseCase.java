package co.com.comercioelectronico.aplicacion.usuario.puerto.entrada;

import co.com.comercioelectronico.aplicacion.usuario.modelo.RegistroUsuario;
import co.com.comercioelectronico.aplicacion.usuario.modelo.UsuarioResumen;

public interface RegistrarUsuarioUseCase {
    UsuarioResumen ejecutar(RegistroUsuario solicitud);
}
