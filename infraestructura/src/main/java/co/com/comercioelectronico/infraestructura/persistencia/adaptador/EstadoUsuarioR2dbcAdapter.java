package co.com.comercioelectronico.infraestructura.persistencia.adaptador;

import co.com.comercioelectronico.aplicacion.usuario.puerto.salida.EstadoUsuarioRepositorioPort;
import co.com.comercioelectronico.dominio.modelo.EstadoUsuario;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.Optional;

@Repository
public class EstadoUsuarioR2dbcAdapter implements EstadoUsuarioRepositorioPort {

    private final DatabaseClient db;

    public EstadoUsuarioR2dbcAdapter(DatabaseClient db) {
        this.db = db;
    }

    @Override
    public Optional<EstadoUsuario> buscarPorCodigo(String codigo) {
        return db.sql("SELECT id_estado_usuario,codigo,nombre,descripcion " +
                        "FROM estados_usuarios WHERE codigo=:codigo AND activo=TRUE")
                .bind("codigo", codigo)
                .map((row, metadata) -> EstadoUsuario.builder()
                        .id(row.get("id_estado_usuario", Long.class))
                        .codigo(row.get("codigo", String.class))
                        .nombre(row.get("nombre", String.class))
                        .descripcion(row.get("descripcion", String.class))
                        .build())
                .one()
                .blockOptional();
    }

    /** Consulta reactiva utilizada por el filtro JWT en cada petición protegida. */
    public Mono<Boolean> estaActivo(Long usuarioId) {
        return db.sql("SELECT COUNT(*) AS total " +
                        "FROM usuarios u " +
                        "INNER JOIN estados_usuarios eu ON eu.id_estado_usuario = u.id_estado_usuario " +
                        "WHERE u.id_usuario = :usuarioId " +
                        "AND eu.codigo = 'ACTIVO' " +
                        "AND eu.activo = TRUE " +
                        "AND u.fecha_eliminacion_logica IS NULL")
                .bind("usuarioId", usuarioId)
                .map((row, metadata) -> row.get("total", Long.class))
                .one()
                .defaultIfEmpty(0L)
                .map(total -> total > 0);
    }
}
