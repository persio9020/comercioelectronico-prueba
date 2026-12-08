package co.com.comercioelectronico.infraestructura.persistencia.adaptador;

import co.com.comercioelectronico.aplicacion.producto.puerto.salida.CatalogoProductoPort;
import co.com.comercioelectronico.dominio.modelo.*;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public class CatalogoProductoR2dbcAdapter implements CatalogoProductoPort {
    private final DatabaseClient db;

    public CatalogoProductoR2dbcAdapter(DatabaseClient db) {
        this.db = db;
    }

    @Override
    public Mono<Categoria> buscarCategoriaActiva(Long id) {
        return db.sql("SELECT c.id_categoria categoria_id,c.nombre categoria_nombre,c.descripcion categoria_descripcion,c.fecha_creacion categoria_fecha_creacion,c.fecha_actualizacion categoria_fecha_actualizacion,ec.id_estado_categoria estado_categoria_id,ec.codigo estado_categoria_codigo,ec.nombre estado_categoria_nombre,ec.descripcion estado_categoria_descripcion FROM categorias c JOIN estados_categorias ec ON ec.id_estado_categoria=c.id_estado_categoria WHERE c.id_categoria=:id AND c.fecha_eliminacion_logica IS NULL AND ec.codigo='ACTIVA'").bind("id", id).map((r, m) -> MapeadorCatalogos.categoria(r)).one().switchIfEmpty(Mono.error(new IllegalArgumentException("La categoría no existe o está inactiva")));
    }

    @Override
    public Mono<Marca> buscarMarcaActiva(Long id) {
        return db.sql("SELECT id_marca marca_id,nombre marca_nombre,descripcion marca_descripcion,activa marca_activa,fecha_creacion marca_fecha_creacion FROM marcas WHERE id_marca=:id AND activa=TRUE").bind("id", id).map((r, m) -> MapeadorCatalogos.marca(r)).one().switchIfEmpty(Mono.error(new IllegalArgumentException("La marca no existe o está inactiva")));
    }

    @Override
    public Mono<EstadoProducto> buscarEstadoPorCodigo(String codigo) {
        return db.sql("SELECT id_estado_producto estado_producto_id,codigo estado_producto_codigo,nombre estado_producto_nombre,descripcion estado_producto_descripcion FROM estados_productos WHERE codigo=:codigo AND activo=TRUE").bind("codigo", codigo).map((r, m) -> MapeadorCatalogos.estadoProducto(r)).one().switchIfEmpty(Mono.error(new IllegalArgumentException("No existe el estado de producto " + codigo)));
    }
}
