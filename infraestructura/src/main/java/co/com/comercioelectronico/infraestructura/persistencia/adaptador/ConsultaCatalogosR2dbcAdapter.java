package co.com.comercioelectronico.infraestructura.persistencia.adaptador;

import co.com.comercioelectronico.aplicacion.catalogo.puerto.salida.ConsultaCatalogosPort;
import co.com.comercioelectronico.dominio.modelo.Categoria;
import co.com.comercioelectronico.dominio.modelo.Marca;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

/** Adaptador R2DBC para consultar categorías y marcas disponibles. */
@Repository
public class ConsultaCatalogosR2dbcAdapter implements ConsultaCatalogosPort {
    private final DatabaseClient db;

    public ConsultaCatalogosR2dbcAdapter(DatabaseClient db) {
        this.db = db;
    }

    @Override
    public Flux<Categoria> listarCategoriasActivas() {
        String sql = """
                SELECT c.id_categoria categoria_id,
                       c.nombre categoria_nombre,
                       c.descripcion categoria_descripcion,
                       c.fecha_creacion categoria_fecha_creacion,
                       c.fecha_actualizacion categoria_fecha_actualizacion,
                       ec.id_estado_categoria estado_categoria_id,
                       ec.codigo estado_categoria_codigo,
                       ec.nombre estado_categoria_nombre,
                       ec.descripcion estado_categoria_descripcion
                  FROM categorias c
                  JOIN estados_categorias ec
                    ON ec.id_estado_categoria = c.id_estado_categoria
                 WHERE c.fecha_eliminacion_logica IS NULL
                   AND ec.codigo = 'ACTIVA'
                   AND ec.activo = TRUE
                 ORDER BY c.nombre ASC
                """;

        return db.sql(sql)
                .map((row, metadata) -> MapeadorCatalogos.categoria(row))
                .all();
    }

    @Override
    public Flux<Marca> listarMarcasActivas() {
        String sql = """
                SELECT id_marca marca_id,
                       nombre marca_nombre,
                       descripcion marca_descripcion,
                       activa marca_activa,
                       fecha_creacion marca_fecha_creacion
                  FROM marcas
                 WHERE activa = TRUE
                 ORDER BY nombre ASC
                """;

        return db.sql(sql)
                .map((row, metadata) -> MapeadorCatalogos.marca(row))
                .all();
    }
}
