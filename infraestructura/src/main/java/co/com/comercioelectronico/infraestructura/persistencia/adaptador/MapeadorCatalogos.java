package co.com.comercioelectronico.infraestructura.persistencia.adaptador;

import co.com.comercioelectronico.dominio.modelo.*;
import io.r2dbc.spi.Row;

import java.time.LocalDateTime;

final class MapeadorCatalogos {
    private MapeadorCatalogos() {
    }

    static Categoria categoria(Row r) {
        return Categoria.builder().id(r.get("categoria_id", Long.class)).nombre(r.get("categoria_nombre", String.class)).descripcion(r.get("categoria_descripcion", String.class)).fechaCreacion(r.get("categoria_fecha_creacion", LocalDateTime.class)).fechaActualizacion(r.get("categoria_fecha_actualizacion", LocalDateTime.class)).estado(EstadoCategoria.builder().id(r.get("estado_categoria_id", Long.class)).codigo(r.get("estado_categoria_codigo", String.class)).nombre(r.get("estado_categoria_nombre", String.class)).descripcion(r.get("estado_categoria_descripcion", String.class)).build()).build();
    }

    static Marca marca(Row r) {
        return Marca.builder().id(r.get("marca_id", Long.class)).nombre(r.get("marca_nombre", String.class)).descripcion(r.get("marca_descripcion", String.class)).activa(r.get("marca_activa", Boolean.class)).fechaCreacion(r.get("marca_fecha_creacion", LocalDateTime.class)).build();
    }

    static EstadoProducto estadoProducto(Row r) {
        return EstadoProducto.builder().id(r.get("estado_producto_id", Long.class)).codigo(r.get("estado_producto_codigo", String.class)).nombre(r.get("estado_producto_nombre", String.class)).descripcion(r.get("estado_producto_descripcion", String.class)).build();
    }
}
