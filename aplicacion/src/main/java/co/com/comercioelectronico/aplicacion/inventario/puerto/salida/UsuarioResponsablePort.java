package co.com.comercioelectronico.aplicacion.inventario.puerto.salida;

import co.com.comercioelectronico.dominio.modelo.Usuario;
import reactor.core.publisher.Mono;

public interface UsuarioResponsablePort {
    Mono<Usuario> buscarPorId(Long id);
}
