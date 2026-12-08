package co.com.comercioelectronico.infraestructura.configuracion;

import co.com.comercioelectronico.aplicacion.autenticacion.caso_uso.AutenticarUsuario;
import co.com.comercioelectronico.aplicacion.autenticacion.puerto.salida.TokenPort;
import co.com.comercioelectronico.aplicacion.usuario.caso_uso.*;
import co.com.comercioelectronico.aplicacion.usuario.puerto.entrada.*;
import co.com.comercioelectronico.aplicacion.autenticacion.puerto.entrada.AutenticarUsuarioUseCase;
import co.com.comercioelectronico.aplicacion.usuario.puerto.salida.*;
import co.com.comercioelectronico.aplicacion.comun.puerto.salida.AuditoriaPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfiguracionUsuarios {
    @Bean
    RegistrarUsuarioUseCase registrarUsuario(UsuarioRepositorioPort u, RolRepositorioPort r, EstadoUsuarioRepositorioPort e, CodificadorContrasenaPort c, AuditoriaPort a) {
        return new RegistrarUsuario(u, r, e, c, a);
    }

    @Bean
    AdministrarUsuarioUseCase administrarUsuario(UsuarioRepositorioPort u, RolRepositorioPort r, EstadoUsuarioRepositorioPort e, AuditoriaPort a) {
        return new AdministrarUsuario(u, r, e, a);
    }

    @Bean
    AutenticarUsuarioUseCase autenticarUsuario(UsuarioRepositorioPort u, CodificadorContrasenaPort c, TokenPort t, AuditoriaPort a) {
        return new AutenticarUsuario(u, c, t, a);
    }
}
