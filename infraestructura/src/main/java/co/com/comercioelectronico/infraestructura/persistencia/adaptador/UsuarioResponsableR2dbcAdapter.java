package co.com.comercioelectronico.infraestructura.persistencia.adaptador;

import co.com.comercioelectronico.aplicacion.inventario.puerto.salida.UsuarioResponsablePort;
import co.com.comercioelectronico.dominio.modelo.Usuario;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public class UsuarioResponsableR2dbcAdapter implements UsuarioResponsablePort {
    private final DatabaseClient db;

    public UsuarioResponsableR2dbcAdapter(DatabaseClient db) {
        this.db = db;
    }

    @Override
    public Mono<Usuario> buscarPorId(Long id) {
        return db.sql("""
                SELECT u.id_usuario, u.nombres, u.apellidos, u.correo_electronico
                FROM usuarios u
                JOIN estados_usuarios eu ON eu.id_estado_usuario = u.id_estado_usuario
                WHERE u.id_usuario = :id
                  AND u.fecha_eliminacion_logica IS NULL
                  AND eu.codigo = 'ACTIVO'
                """)
                .bind("id", id)
                .map((row, metadata) -> Usuario.builder()
                        .id(row.get("id_usuario", Long.class))
                        .nombre(row.get("nombres", String.class))
                        .apellido(row.get("apellidos", String.class))
                        .correoElectronico(row.get("correo_electronico", String.class))
                        .build())
                .one()
                .switchIfEmpty(Mono.error(new IllegalArgumentException(
                        "No existe un usuario responsable activo con identificador " + id)));
    }
}
