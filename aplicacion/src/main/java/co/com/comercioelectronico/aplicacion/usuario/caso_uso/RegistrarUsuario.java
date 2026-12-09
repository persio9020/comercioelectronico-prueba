package co.com.comercioelectronico.aplicacion.usuario.caso_uso;

import co.com.comercioelectronico.aplicacion.usuario.mapeador.MapeadorUsuario;
import co.com.comercioelectronico.aplicacion.usuario.modelo.RegistroUsuario;
import co.com.comercioelectronico.aplicacion.usuario.modelo.UsuarioResumen;
import co.com.comercioelectronico.aplicacion.usuario.puerto.entrada.RegistrarUsuarioUseCase;
import co.com.comercioelectronico.aplicacion.usuario.puerto.salida.*;
import co.com.comercioelectronico.aplicacion.comun.puerto.salida.AuditoriaPort;
import co.com.comercioelectronico.dominio.excepcion.ReglaNegocioException;
import co.com.comercioelectronico.dominio.modelo.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class RegistrarUsuario implements RegistrarUsuarioUseCase {
    private static final ZoneId ZONA_HORARIA = ZoneId.of("America/Bogota");
    private static final Pattern CORREO = Pattern.compile("^[^\\s@]++@[^\\s@.]++(?:\\.[^\\s@.]++)++$");
    private static final Pattern CONTRASENA = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{8,}$");

    private final UsuarioRepositorioPort usuarios;
    private final RolRepositorioPort roles;
    private final EstadoUsuarioRepositorioPort estados;
    private final CodificadorContrasenaPort codificador;
    private final AuditoriaPort auditoria;

    public RegistrarUsuario(UsuarioRepositorioPort usuarios, RolRepositorioPort roles,
                            EstadoUsuarioRepositorioPort estados,
                            CodificadorContrasenaPort codificador,
                            AuditoriaPort auditoria) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.estados = estados;
        this.codificador = codificador;
        this.auditoria = auditoria;
    }

    @Override
    public UsuarioResumen ejecutar(RegistroUsuario solicitud) {
        validar(solicitud);
        String correo = solicitud.correoElectronico().trim().toLowerCase(Locale.ROOT);

        if (usuarios.existePorCorreo(correo)) {
            throw new ReglaNegocioException("Ya existe un usuario registrado con ese correo electrónico.");
        }

        EstadoUsuario estadoActivo = estados.buscarPorCodigo("ACTIVO")
                .orElseThrow(() -> new ReglaNegocioException("No existe el estado ACTIVO en el catálogo."));
        Rol rolCliente = roles.buscarPorNombre("CLIENTE")
                .orElseThrow(() -> new ReglaNegocioException("No existe el rol CLIENTE."));

        LocalDateTime ahora = LocalDateTime.now(ZONA_HORARIA);
        Usuario nuevo = Usuario.builder()
                .nombre(solicitud.nombre().trim())
                .apellido(solicitud.apellido().trim())
                .correoElectronico(correo)
                .contrasenaHash(codificador.codificar(solicitud.contrasena()))
                .estado(estadoActivo)
                .roles(List.of(rolCliente))
                .fechaCreacion(ahora)
                .fechaActualizacion(ahora)
                .build();

        Usuario guardado = usuarios.guardar(nuevo);
        auditoria.registrar(guardado.getId(), "REGISTRO", "USUARIO",
                guardado.getId(), "Registro de cuenta de cliente.");
        return MapeadorUsuario.aResumen(guardado);
    }

    private void validar(RegistroUsuario solicitud) {
        if (solicitud == null) throw new ReglaNegocioException("La solicitud de registro es obligatoria.");
        if (vacio(solicitud.nombre())) throw new ReglaNegocioException("El nombre es obligatorio.");
        if (vacio(solicitud.apellido())) throw new ReglaNegocioException("El apellido es obligatorio.");
        if (vacio(solicitud.correoElectronico()) ||
                !CORREO.matcher(solicitud.correoElectronico().trim()).matches()) {
            throw new ReglaNegocioException("El correo electrónico no tiene un formato válido.");
        }
        if (solicitud.contrasena() == null
                || !CONTRASENA.matcher(solicitud.contrasena()).matches()) {
            throw new ReglaNegocioException(
                    "La contraseña debe tener al menos 8 caracteres, una letra y un número.");
        }
    }

    private boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }
}
