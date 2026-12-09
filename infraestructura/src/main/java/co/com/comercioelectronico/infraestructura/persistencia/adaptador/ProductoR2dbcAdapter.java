package co.com.comercioelectronico.infraestructura.persistencia.adaptador;

import co.com.comercioelectronico.aplicacion.comun.modelo.Pagina;
import co.com.comercioelectronico.aplicacion.producto.modelo.FiltroProductos;
import co.com.comercioelectronico.aplicacion.producto.puerto.salida.ProductoRepositorioPort;
import co.com.comercioelectronico.dominio.modelo.Producto;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Repository
public class ProductoR2dbcAdapter implements ProductoRepositorioPort {
    private static final String CAMPO_DESCRIPCION = "descripcion";
    private static final String CAMPO_ESTADO = "estado";
    private static final String CAMPO_NOMBRE = "nombre";
    private static final String CAMPO_MARCA = "marca";
    private static final String CAMPO_PRECIO = "precio";
    private static final String CAMPO_CATEGORIA = "categoria";

    private static final String SELECT = "SELECT p.id_producto,p.sku,p.nombre,p.descripcion,p.precio_venta,p.fecha_creacion,p.fecha_actualizacion,c.id_categoria categoria_id,c.nombre categoria_nombre,c.descripcion categoria_descripcion,c.fecha_creacion categoria_fecha_creacion,c.fecha_actualizacion categoria_fecha_actualizacion,ec.id_estado_categoria estado_categoria_id,ec.codigo estado_categoria_codigo,ec.nombre estado_categoria_nombre,ec.descripcion estado_categoria_descripcion,m.id_marca marca_id,m.nombre marca_nombre,m.descripcion marca_descripcion,m.activa marca_activa,m.fecha_creacion marca_fecha_creacion,ep.id_estado_producto estado_producto_id,ep.codigo estado_producto_codigo,ep.nombre estado_producto_nombre,ep.descripcion estado_producto_descripcion FROM productos p JOIN categorias c ON c.id_categoria=p.id_categoria JOIN estados_categorias ec ON ec.id_estado_categoria=c.id_estado_categoria JOIN marcas m ON m.id_marca=p.id_marca JOIN estados_productos ep ON ep.id_estado_producto=p.id_estado_producto";
    private final DatabaseClient db;

    public ProductoR2dbcAdapter(DatabaseClient db) {
        this.db = db;
    }

    @Override
    public Mono<Producto> guardar(Producto p) {
        if (p.getId() == null) {
            return db.sql("INSERT INTO productos(sku,nombre,descripcion,precio_venta,id_categoria,id_marca,id_estado_producto) VALUES(:sku,:nombre,:descripcion,:precio,:categoria,:marca,:estado)").bind("sku", p.getSku()).bind(CAMPO_NOMBRE, p.getNombre()).bind(CAMPO_DESCRIPCION, p.getDescripcion() == null ? "" : p.getDescripcion()).bind(CAMPO_PRECIO, p.getPrecioVenta()).bind(CAMPO_CATEGORIA, p.getCategoria().getId()).bind(CAMPO_MARCA, p.getMarca().getId()).bind(CAMPO_ESTADO, p.getEstado().getId()).fetch().rowsUpdated().then(buscarPorSku(p.getSku()));
        }
        return db.sql("UPDATE productos SET sku=:sku,nombre=:nombre,descripcion=:descripcion,precio_venta=:precio,id_categoria=:categoria,id_marca=:marca,id_estado_producto=:estado,fecha_actualizacion=CURRENT_TIMESTAMP(6) WHERE id_producto=:id AND fecha_eliminacion_logica IS NULL").bind("sku", p.getSku()).bind(CAMPO_NOMBRE, p.getNombre()).bind(CAMPO_DESCRIPCION, p.getDescripcion() == null ? "" : p.getDescripcion()).bind(CAMPO_PRECIO, p.getPrecioVenta()).bind(CAMPO_CATEGORIA, p.getCategoria().getId()).bind(CAMPO_MARCA, p.getMarca().getId()).bind(CAMPO_ESTADO, p.getEstado().getId()).bind("id", p.getId()).fetch().rowsUpdated().flatMap(n -> n == 0 ? Mono.empty() : buscarPorId(p.getId()));
    }

    @Override
    public Mono<Producto> buscarPorId(Long id) {
        return db.sql(SELECT + " WHERE p.id_producto=:id AND p.fecha_eliminacion_logica IS NULL").bind("id", id).map((r, m) -> map(r)).one();
    }

    @Override
    public Mono<Producto> buscarPorSku(String sku) {
        // Se incluyen productos desactivados: el SKU es único en toda la tabla,
        // incluso cuando el producto tiene eliminación lógica.
        return db.sql(SELECT + " WHERE p.sku=:sku")
                .bind("sku", sku)
                .map((r, m) -> map(r))
                .one();
    }

    @Override
    public Mono<Void> desactivar(Long id) {
        return db.sql("UPDATE productos SET fecha_eliminacion_logica=CURRENT_TIMESTAMP(6),id_estado_producto=(SELECT id_estado_producto FROM estados_productos WHERE codigo='INACTIVO' LIMIT 1) WHERE id_producto=:id AND fecha_eliminacion_logica IS NULL").bind("id", id).fetch().rowsUpdated().flatMap(n -> n == 0
                ? Mono.error(new co.com.comercioelectronico.dominio.excepcion.RecursoNoEncontradoException(
                        "No existe un producto activo con identificador " + id + "."))
                : Mono.empty()).then();
    }

    @Override
    public Mono<Pagina<Producto>> buscar(FiltroProductos f) {
        StringBuilder w = new StringBuilder(" WHERE p.fecha_eliminacion_logica IS NULL ");
        Map<String, Object> ps = new LinkedHashMap<>();
        if (f.texto() != null && !f.texto().isBlank()) {
            w.append(" AND (p.nombre LIKE :texto OR p.descripcion LIKE :texto OR p.sku LIKE :texto) ");
            ps.put("texto", "%" + f.texto().trim() + "%");
        }
        if (f.categoriaId() != null) {
            w.append(" AND p.id_categoria=:categoria ");
            ps.put(CAMPO_CATEGORIA, f.categoriaId());
        }
        if (f.marcaId() != null) {
            w.append(" AND p.id_marca=:marca ");
            ps.put(CAMPO_MARCA, f.marcaId());
        }
        if (f.estadoId() != null) {
            w.append(" AND p.id_estado_producto=:estado ");
            ps.put(CAMPO_ESTADO, f.estadoId());
        }
        if (f.precioMinimo() != null) {
            w.append(" AND p.precio_venta>=:minimo ");
            ps.put("minimo", f.precioMinimo());
        }
        if (f.precioMaximo() != null) {
            w.append(" AND p.precio_venta<=:maximo ");
            ps.put("maximo", f.precioMaximo());
        }
        String order = switch (Objects.toString(f.orden(), CAMPO_NOMBRE).toLowerCase()) {
            case CAMPO_PRECIO, "precio_venta" -> "p.precio_venta";
            case "fecha", "fecha_creacion" -> "p.fecha_creacion";
            case "sku" -> "p.sku";
            default -> "p.nombre";
        };
        String dir = "desc".equalsIgnoreCase(f.direccion()) ? "DESC" : "ASC";
        DatabaseClient.GenericExecuteSpec count = db.sql("SELECT COUNT(*) total FROM productos p" + w);
        DatabaseClient.GenericExecuteSpec rows = db.sql(SELECT + w + " ORDER BY " + order + " " + dir + " LIMIT :limite OFFSET :offset");
        for (var e : ps.entrySet()) {
            count = count.bind(e.getKey(), e.getValue());
            rows = rows.bind(e.getKey(), e.getValue());
        }
        rows = rows.bind("limite", f.tamano()).bind("offset", (long) f.pagina() * f.tamano());
        Mono<Long> total = count.map((r, m) -> r.get("total", Long.class)).one().defaultIfEmpty(0L);
        Mono<List<Producto>> contenido = rows.map((r, m) -> map(r)).all().collectList();
        return Mono.zip(contenido, total).map(t -> new Pagina<>(t.getT1(), f.pagina(), f.tamano(), t.getT2()));
    }

    private Producto map(io.r2dbc.spi.Row r) {
        return Producto.builder().id(r.get("id_producto", Long.class)).sku(r.get("sku", String.class)).nombre(r.get(CAMPO_NOMBRE, String.class)).descripcion(r.get(CAMPO_DESCRIPCION, String.class)).precioVenta(r.get("precio_venta", BigDecimal.class)).fechaCreacion(r.get("fecha_creacion", LocalDateTime.class)).fechaActualizacion(r.get("fecha_actualizacion", LocalDateTime.class)).categoria(MapeadorCatalogos.categoria(r)).marca(MapeadorCatalogos.marca(r)).estado(MapeadorCatalogos.estadoProducto(r)).build();
    }
}
