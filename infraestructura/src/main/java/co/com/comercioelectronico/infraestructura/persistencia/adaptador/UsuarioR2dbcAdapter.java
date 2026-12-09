package co.com.comercioelectronico.infraestructura.persistencia.adaptador;

import co.com.comercioelectronico.aplicacion.comun.modelo.Pagina;
import co.com.comercioelectronico.aplicacion.usuario.modelo.FiltroUsuarios;
import co.com.comercioelectronico.aplicacion.usuario.puerto.salida.UsuarioRepositorioPort;
import co.com.comercioelectronico.dominio.modelo.*;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.*;

@Repository
public class UsuarioR2dbcAdapter implements UsuarioRepositorioPort {
    private static final String CAMPO_CORREO = "correo";
    private static final String COLUMNA_ID_USUARIO = "id_usuario";
    private static final String CAMPO_ESTADO = "estado";

    private final DatabaseClient db;
    private final TransactionalOperator tx;

    public UsuarioR2dbcAdapter(DatabaseClient db, TransactionalOperator tx) {
        this.db = db;
        this.tx = tx;
    }

    @Override
    public boolean existePorCorreo(String correo) {
        return db.sql("SELECT COUNT(*) total FROM usuarios WHERE correo_electronico=:correo AND fecha_eliminacion_logica IS NULL")
                .bind(CAMPO_CORREO, correo).map((r, m) -> r.get("total", Long.class)).one().defaultIfEmpty(0L).map(n -> n > 0).block();
    }

    @Override
    public Optional<Usuario> buscarPorId(Long id) {
        return Optional.ofNullable(consultar("u.id_usuario=:id", "id", id));
    }

    @Override
    public Optional<Usuario> buscarPorCorreo(String correo) {
        return Optional.ofNullable(consultar("u.correo_electronico=:correo", CAMPO_CORREO, correo));
    }

    private Usuario consultar(String condicion, String parametro, Object valor) {
        String sql = "SELECT u.id_usuario,u.nombres,u.apellidos,u.correo_electronico,u.contrasena_hash,u.fecha_creacion,u.fecha_actualizacion, " +
                "eu.id_estado_usuario,eu.codigo estado_codigo,eu.nombre estado_nombre,eu.descripcion estado_descripcion, " +
                "r.id_rol,r.nombre rol_nombre,r.descripcion rol_descripcion " +
                "FROM usuarios u JOIN estados_usuarios eu ON eu.id_estado_usuario=u.id_estado_usuario " +
                "LEFT JOIN usuarios_roles ur ON ur.id_usuario=u.id_usuario LEFT JOIN roles r ON r.id_rol=ur.id_rol " +
                "WHERE " + condicion + " AND u.fecha_eliminacion_logica IS NULL";
        return db.sql(sql).bind(parametro, valor).map((row, meta) -> new FilaUsuario(
                        row.get(COLUMNA_ID_USUARIO, Long.class), row.get("nombres", String.class), row.get("apellidos", String.class),
                        row.get("correo_electronico", String.class), row.get("contrasena_hash", String.class),
                        row.get("fecha_creacion", LocalDateTime.class), row.get("fecha_actualizacion", LocalDateTime.class),
                        row.get("id_estado_usuario", Long.class), row.get("estado_codigo", String.class),
                        row.get("estado_nombre", String.class), row.get("estado_descripcion", String.class),
                        row.get("id_rol", Long.class), row.get("rol_nombre", String.class), row.get("rol_descripcion", String.class)))
                .all().collectList().map(rows -> {
                    if (rows.isEmpty()) return null;
                    FilaUsuario first = rows.get(0);
                    EstadoUsuario estado = EstadoUsuario.builder().id(first.estadoId()).codigo(first.estadoCodigo()).nombre(first.estadoNombre()).descripcion(first.estadoDescripcion()).build();
                    List<Rol> roles = new ArrayList<>();
                    for (FilaUsuario row : rows) {
                        if (row.rolId() != null)
                            roles.add(Rol.builder().id(row.rolId()).nombre(row.rolNombre()).descripcion(row.rolDescripcion()).build());
                    }
                    return Usuario.builder().id(first.id()).nombre(first.nombre()).apellido(first.apellido()).correoElectronico(first.correo()).contrasenaHash(first.hash()).estado(estado).roles(roles).fechaCreacion(first.fechaCreacion()).fechaActualizacion(first.fechaActualizacion()).build();
                }).block();
    }

    private record FilaUsuario(Long id, String nombre, String apellido, String correo, String hash,
                               LocalDateTime fechaCreacion, LocalDateTime fechaActualizacion, Long estadoId,
                               String estadoCodigo, String estadoNombre, String estadoDescripcion, Long rolId,
                               String rolNombre, String rolDescripcion) {
    }

    @Override
    public Usuario guardar(Usuario usuario) {
        return tx.transactional(Mono.defer(() -> {
            Mono<Long> idMono;
            if (usuario.getId() == null) {
                idMono = db.sql("INSERT INTO usuarios(nombres,apellidos,correo_electronico,contrasena_hash,id_estado_usuario) VALUES(:nombre,:apellido,:correo,:hash,:estado)")
                        .bind("nombre", usuario.getNombre()).bind("apellido", usuario.getApellido()).bind(CAMPO_CORREO, usuario.getCorreoElectronico()).bind("hash", usuario.getContrasenaHash()).bind(CAMPO_ESTADO, usuario.getEstado().getId())
                        .filter((statement, next) -> next.execute(statement.returnGeneratedValues(COLUMNA_ID_USUARIO)))
                        .map((row, meta) -> row.get(COLUMNA_ID_USUARIO, Long.class)).one();
            } else {
                idMono = db.sql("UPDATE usuarios SET nombres=:nombre,apellidos=:apellido,correo_electronico=:correo,contrasena_hash=:hash,id_estado_usuario=:estado,fecha_actualizacion=CURRENT_TIMESTAMP(6) WHERE id_usuario=:id AND fecha_eliminacion_logica IS NULL")
                        .bind("nombre", usuario.getNombre()).bind("apellido", usuario.getApellido()).bind(CAMPO_CORREO, usuario.getCorreoElectronico()).bind("hash", usuario.getContrasenaHash()).bind(CAMPO_ESTADO, usuario.getEstado().getId()).bind("id", usuario.getId()).fetch().rowsUpdated().flatMap(n -> n == 0 ? Mono.error(new NoSuchElementException("Usuario no encontrado")) : Mono.just(usuario.getId()));
            }
            return idMono.flatMap(id -> db.sql("DELETE FROM usuarios_roles WHERE id_usuario=:id").bind("id", id).fetch().rowsUpdated().thenMany(reactor.core.publisher.Flux.fromIterable(usuario.getRoles() == null ? List.<Rol>of() : usuario.getRoles()))
                    .concatMap(rol -> db.sql("INSERT INTO usuarios_roles(id_usuario,id_rol) VALUES(:usuario,:rol)").bind("usuario", id).bind("rol", rol.getId()).fetch().rowsUpdated())
                    .then(Mono.fromSupplier(() -> {
                        usuario.setId(id);
                        return usuario;
                    })));
        })).block();
    }

    @Override
    public Pagina<Usuario> listar(FiltroUsuarios filtro) {
        StringBuilder where = new StringBuilder(" WHERE u.fecha_eliminacion_logica IS NULL ");
        Map<String, Object> params = new LinkedHashMap<>();
        if (filtro.texto() != null && !filtro.texto().isBlank()) {
            where.append(" AND (u.nombres LIKE :texto OR u.apellidos LIKE :texto OR u.correo_electronico LIKE :texto) ");
            params.put("texto", "%" + filtro.texto().trim() + "%");
        }
        if (filtro.codigoEstado() != null && !filtro.codigoEstado().isBlank()) {
            where.append(" AND eu.codigo=:estado ");
            params.put(CAMPO_ESTADO, filtro.codigoEstado().trim().toUpperCase(Locale.ROOT));
        }
        DatabaseClient.GenericExecuteSpec count = db.sql("SELECT COUNT(*) total FROM usuarios u JOIN estados_usuarios eu ON eu.id_estado_usuario=u.id_estado_usuario" + where);
        DatabaseClient.GenericExecuteSpec rows = db.sql("SELECT u.id_usuario FROM usuarios u JOIN estados_usuarios eu ON eu.id_estado_usuario=u.id_estado_usuario" + where + " ORDER BY u.fecha_creacion DESC LIMIT :limite OFFSET :offset");
        for (var e : params.entrySet()) {
            count = count.bind(e.getKey(), e.getValue());
            rows = rows.bind(e.getKey(), e.getValue());
        }
        long total = count.map((r, m) -> r.get("total", Long.class)).one().defaultIfEmpty(0L).block();
        List<Long> ids = rows.bind("limite", filtro.tamano()).bind("offset", (long) filtro.pagina() * filtro.tamano()).map((r, m) -> r.get(COLUMNA_ID_USUARIO, Long.class)).all().collectList().block();
        List<Usuario> users = ids.stream().map(this::buscarPorId).flatMap(Optional::stream).toList();
        return new Pagina<>(users, filtro.pagina(), filtro.tamano(), total);
    }
}
