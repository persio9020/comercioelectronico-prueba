package co.com.comercioelectronico.aplicacion.autenticacion.caso_uso;

import co.com.comercioelectronico.aplicacion.autenticacion.modelo.*;
import co.com.comercioelectronico.aplicacion.autenticacion.puerto.entrada.AutenticarUsuarioUseCase;
import co.com.comercioelectronico.aplicacion.autenticacion.puerto.salida.TokenPort;
import co.com.comercioelectronico.aplicacion.usuario.puerto.salida.CodificadorContrasenaPort;
import co.com.comercioelectronico.aplicacion.usuario.puerto.salida.UsuarioRepositorioPort;
import co.com.comercioelectronico.aplicacion.comun.puerto.salida.AuditoriaPort;
import co.com.comercioelectronico.dominio.excepcion.ReglaNegocioException;
import co.com.comercioelectronico.dominio.modelo.Rol;
import co.com.comercioelectronico.dominio.modelo.Usuario;
import java.util.List;
import java.util.Locale;

public class AutenticarUsuario implements AutenticarUsuarioUseCase {
    private final UsuarioRepositorioPort usuarios;
    private final CodificadorContrasenaPort codificador;
    private final TokenPort tokens;
    private final AuditoriaPort auditoria;

    public AutenticarUsuario(UsuarioRepositorioPort usuarios,
                             CodificadorContrasenaPort codificador,
                             TokenPort tokens, AuditoriaPort auditoria) {
        this.usuarios = usuarios;
        this.codificador = codificador;
        this.tokens = tokens;
        this.auditoria = auditoria;
    }

    @Override
    public SesionAutenticada ejecutar(CredencialesAcceso credenciales) {
        if (credenciales == null || credenciales.correoElectronico() == null
                || credenciales.correoElectronico().isBlank()
                || credenciales.contrasena() == null || credenciales.contrasena().isBlank()) {
            throw new ReglaNegocioException("Correo electrónico y contraseña son obligatorios.");
        }

        String correo = credenciales.correoElectronico().trim().toLowerCase(Locale.ROOT);
        Usuario usuario = usuarios.buscarPorCorreo(correo)
                .orElseThrow(() -> new ReglaNegocioException("Credenciales incorrectas."));

        if (usuario.getEstado() == null || !"ACTIVO".equalsIgnoreCase(usuario.getEstado().getCodigo())) {
            throw new ReglaNegocioException("El usuario no está habilitado para iniciar sesión.");
        }
        if (!codificador.coincide(credenciales.contrasena(), usuario.getContrasenaHash())) {
            throw new ReglaNegocioException("Credenciales incorrectas.");
        }

        List<String> nombresRoles = usuario.getRoles() == null ? List.of()
                : usuario.getRoles().stream().map(Rol::getNombre).toList();
        TokenPort.TokenGenerado token = tokens.generar(
                usuario.getId(), usuario.getCorreoElectronico(), nombresRoles);

        auditoria.registrar(usuario.getId(), "INICIO_SESION", "USUARIO", usuario.getId(),
                "Inicio de sesión exitoso.");
        return new SesionAutenticada(usuario.getId(), usuario.getNombre(),
                usuario.getCorreoElectronico(), nombresRoles, token.valor(), token.expiraEnSegundos());
    }
}
