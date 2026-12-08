package co.com.comercioelectronico.infraestructura.persistencia.adaptador;

import co.com.comercioelectronico.aplicacion.usuario.puerto.salida.RolRepositorioPort;
import co.com.comercioelectronico.dominio.modelo.Rol;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class RolR2dbcAdapter implements RolRepositorioPort {
    private final DatabaseClient db;

    public RolR2dbcAdapter(DatabaseClient db) {
        this.db = db;
    }

    public Optional<Rol> buscarPorNombre(String nombre) {
        return db.sql("SELECT id_rol,nombre,descripcion FROM roles WHERE nombre=:nombre AND activo=TRUE").bind("nombre", nombre).map((r, m) -> Rol.builder().id(r.get("id_rol", Long.class)).nombre(r.get("nombre", String.class)).descripcion(r.get("descripcion", String.class)).build()).one().blockOptional();
    }
}
