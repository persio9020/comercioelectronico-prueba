package co.com.comercioelectronico.infraestructura.persistencia.adaptador;

import co.com.comercioelectronico.aplicacion.comun.puerto.salida.AuditoriaPort;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;

@Repository
public class AuditoriaR2dbcAdapter implements AuditoriaPort {
    private final DatabaseClient db;

    public AuditoriaR2dbcAdapter(DatabaseClient db) {
        this.db = db;
    }

    public void registrar(Long actor, String accion, String entidad, Long id, String detalle) {
        var q = db.sql("INSERT INTO auditoria(id_usuario,accion,entidad,identificador_registro) VALUES(:actor,:accion,:entidad,:registro)")
                .bind("accion", accion).bind("entidad", entidad).bind("registro", id == null ? "" : id.toString());
        if (actor == null) q = q.bindNull("actor", Long.class);
        else q = q.bind("actor", actor);
        q.fetch().rowsUpdated().block();
    }
}
