package co.com.comercioelectronico.aplicacion.usuario.caso_uso;

import co.com.comercioelectronico.aplicacion.comun.modelo.Pagina;
import co.com.comercioelectronico.aplicacion.comun.puerto.salida.AuditoriaPort;
import co.com.comercioelectronico.aplicacion.usuario.mapeador.MapeadorUsuario;
import co.com.comercioelectronico.aplicacion.usuario.modelo.*;
import co.com.comercioelectronico.aplicacion.usuario.puerto.entrada.AdministrarUsuarioUseCase;
import co.com.comercioelectronico.aplicacion.usuario.puerto.salida.*;
import co.com.comercioelectronico.dominio.excepcion.ReglaNegocioException;
import co.com.comercioelectronico.dominio.modelo.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.regex.Pattern;
import java.util.Locale;

public class AdministrarUsuario implements AdministrarUsuarioUseCase {
    private static final String ENTIDAD_USUARIO = "USUARIO";
    private static final String ROL_ADMINISTRADOR = "ADMINISTRADOR";
    private static final ZoneId ZONA_HORARIA = ZoneId.of("America/Bogota");
    private static final Pattern PATRON_CORREO = Pattern.compile("^[^\\s@]++@[^\\s@.]++(?:\\.[^\\s@.]++)++$");
    private final UsuarioRepositorioPort usuarios;
    private final RolRepositorioPort roles;
    private final EstadoUsuarioRepositorioPort estados;
    private final AuditoriaPort auditoria;

    public AdministrarUsuario(UsuarioRepositorioPort usuarios, RolRepositorioPort roles,
                              EstadoUsuarioRepositorioPort estados, AuditoriaPort auditoria) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.estados = estados;
        this.auditoria = auditoria;
    }

    @Override
    public UsuarioResumen consultarPorId(Long actorId, Long usuarioId) {
        Usuario actor = obtenerUsuario(actorId);
        validarPuedeConsultar(actor, usuarioId);
        return MapeadorUsuario.aResumen(obtenerUsuario(usuarioId));
    }

    @Override
    public Pagina<UsuarioResumen> listar(Long actorId, FiltroUsuarios filtro) {
        validarAdministrador(obtenerUsuario(actorId));
        Pagina<Usuario> pagina = usuarios.listar(filtro);
        return new Pagina<>(pagina.contenido().stream().map(MapeadorUsuario::aResumen).toList(),
                pagina.pagina(), pagina.tamano(), pagina.totalElementos());
    }

    @Override
    public UsuarioResumen actualizar(Long actorId, Long usuarioId, ActualizacionUsuario solicitud) {
        Usuario actor = obtenerUsuario(actorId);
        validarPuedeModificarPerfil(actor, usuarioId);
        if (solicitud == null || vacio(solicitud.nombre()) || vacio(solicitud.apellido())
                || vacio(solicitud.correoElectronico())) {
            throw new ReglaNegocioException("Nombre, apellido y correo electrónico son obligatorios.");
        }

        Usuario usuario = obtenerUsuario(usuarioId);
        String nuevoCorreo = solicitud.correoElectronico().trim().toLowerCase(Locale.ROOT);
        if (!PATRON_CORREO.matcher(nuevoCorreo).matches()) {
            throw new ReglaNegocioException("El correo electrónico no tiene un formato válido.");
        }
        if (!nuevoCorreo.equalsIgnoreCase(usuario.getCorreoElectronico())
                && usuarios.existePorCorreo(nuevoCorreo)) {
            throw new ReglaNegocioException("Ya existe un usuario registrado con ese correo electrónico.");
        }

        usuario.setNombre(solicitud.nombre().trim());
        usuario.setApellido(solicitud.apellido().trim());
        usuario.setCorreoElectronico(nuevoCorreo);
        usuario.setFechaActualizacion(LocalDateTime.now(ZONA_HORARIA));
        Usuario guardado = usuarios.guardar(usuario);
        auditoria.registrar(actorId, "ACTUALIZACION", ENTIDAD_USUARIO, usuarioId,
                "Actualización de datos del usuario.");
        return MapeadorUsuario.aResumen(guardado);
    }

    @Override
    public UsuarioResumen cambiarEstado(Long actorId, Long usuarioId, String codigoEstado) {
        validarAdministrador(obtenerUsuario(actorId));
        if (codigoEstado == null || codigoEstado.isBlank()) {
            throw new ReglaNegocioException("El código de estado es obligatorio.");
        }
        EstadoUsuario estado = estados.buscarPorCodigo(codigoEstado.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new ReglaNegocioException("El estado solicitado no existe."));
        Usuario usuario = obtenerUsuario(usuarioId);
        usuario.setEstado(estado);
        usuario.setFechaActualizacion(LocalDateTime.now(ZONA_HORARIA));
        Usuario guardado = usuarios.guardar(usuario);
        auditoria.registrar(actorId, "CAMBIO_ESTADO", ENTIDAD_USUARIO, usuarioId,
                "Nuevo estado: " + estado.getCodigo());
        return MapeadorUsuario.aResumen(guardado);
    }

    @Override
    public UsuarioResumen asignarRol(Long actorId, Long usuarioId, String nombreRol) {
        validarAdministrador(obtenerUsuario(actorId));
        if (nombreRol == null || nombreRol.isBlank()) {
            throw new ReglaNegocioException("El nombre del rol es obligatorio.");
        }
        Rol rol = roles.buscarPorNombre(nombreRol.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new ReglaNegocioException("El rol solicitado no existe."));
        Usuario usuario = obtenerUsuario(usuarioId);
        List<Rol> rolesActuales = usuario.getRoles() == null
                ? new java.util.ArrayList<>() : new java.util.ArrayList<>(usuario.getRoles());
        boolean existe = rolesActuales.stream().anyMatch(r -> r.getId().equals(rol.getId()));
        if (!existe) rolesActuales.add(rol);
        usuario.setRoles(rolesActuales);
        usuario.setFechaActualizacion(LocalDateTime.now(ZONA_HORARIA));
        Usuario guardado = usuarios.guardar(usuario);
        auditoria.registrar(actorId, "ASIGNACION_ROL", ENTIDAD_USUARIO, usuarioId,
                "Rol asignado: " + rol.getNombre());
        return MapeadorUsuario.aResumen(guardado);
    }

    @Override
    public List<String> consultarMisRoles(Long actorId) {
        Usuario usuario = obtenerUsuario(actorId);
        return usuario.getRoles() == null ? List.of()
                : usuario.getRoles().stream().map(Rol::getNombre).toList();
    }

    private Usuario obtenerUsuario(Long id) {
        if (id == null) throw new ReglaNegocioException("El identificador del usuario es obligatorio.");
        return usuarios.buscarPorId(id)
                .orElseThrow(() -> new ReglaNegocioException("El usuario solicitado no existe."));
    }

    private void validarAdministrador(Usuario actor) {
        if (actor.getRoles() == null || actor.getRoles().stream()
                .noneMatch(r -> ROL_ADMINISTRADOR.equalsIgnoreCase(r.getNombre()))) {
            throw new ReglaNegocioException("No tiene permisos para realizar esta operación.");
        }
    }

    private void validarPuedeConsultar(Usuario actor, Long usuarioObjetivoId) {
        if (!esAdministrador(actor) && !actor.getId().equals(usuarioObjetivoId)) {
            throw new ReglaNegocioException("Solo puede consultar su propio perfil.");
        }
    }

    private void validarPuedeModificarPerfil(Usuario actor, Long usuarioObjetivoId) {
        if (!esAdministrador(actor) && !actor.getId().equals(usuarioObjetivoId)) {
            throw new ReglaNegocioException("Solo puede modificar su propio perfil.");
        }
    }

    private boolean esAdministrador(Usuario usuario) {
        return usuario.getRoles() != null && usuario.getRoles().stream()
                .anyMatch(r -> ROL_ADMINISTRADOR.equalsIgnoreCase(r.getNombre()));
    }

    private boolean vacio(String valor) { return valor == null || valor.isBlank(); }
}
