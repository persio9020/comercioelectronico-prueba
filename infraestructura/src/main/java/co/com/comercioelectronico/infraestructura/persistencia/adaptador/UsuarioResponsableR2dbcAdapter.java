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
        return db.sql("SELECT id_usuario,nombres,apellidos,correo_electronico FROM usuarios WHERE id_usuario=:id AND fecha_eliminacion_logica IS NULL")
                .bind("id", id).map((r, m) -> Usuario.builder().id(r.get("id_usuario", Long.class)).nombre(r.get("nombres", String.class)).apellido(r.get("apellidos", String.class)).correoElectronico(r.get("correo_electronico", String.class)).build()).one().switchIfEmpty(Mono.error(new IllegalArgumentException("No existe el usuario responsable " + id)));
    }
}
