package co.com.comercioelectronico.infraestructura.persistencia.adaptador;

import co.com.comercioelectronico.aplicacion.inventario.puerto.salida.MovimientoInventarioRepositorioPort;
import co.com.comercioelectronico.dominio.enumeracion.TipoMovimientoInventario;
import co.com.comercioelectronico.dominio.modelo.MovimientoInventario;
import co.com.comercioelectronico.dominio.modelo.Producto;
import co.com.comercioelectronico.dominio.modelo.Usuario;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Repository
public class MovimientoInventarioR2dbcAdapter implements MovimientoInventarioRepositorioPort {
    private final DatabaseClient db;

    public MovimientoInventarioR2dbcAdapter(DatabaseClient db) {
        this.db = db;
    }

    @Override
    public Mono<MovimientoInventario> guardar(MovimientoInventario movimiento) {
        DatabaseClient.GenericExecuteSpec spec = db.sql("""
                INSERT INTO movimientos_inventario (
                    id_producto, id_usuario, id_orden, id_detalle_orden,
                    tipo_movimiento, cantidad,
                    stock_fisico_anterior, stock_fisico_posterior,
                    stock_reservado_anterior, stock_reservado_posterior, motivo
                ) VALUES (
                    :producto, :usuario, :orden, :detalle,
                    :tipo, :cantidad, :fisicoAntes, :fisicoDespues,
                    :reservadoAntes, :reservadoDespues, :motivo
                )
                """)
                .bind("producto", movimiento.getProducto().getId())
                .bind("usuario", movimiento.getUsuarioResponsable().getId())
                .bind("tipo", movimiento.getTipoMovimiento().name())
                .bind("cantidad", movimiento.getCantidad())
                .bind("fisicoAntes", movimiento.getStockFisicoAnterior())
                .bind("fisicoDespues", movimiento.getStockFisicoPosterior())
                .bind("reservadoAntes", movimiento.getStockReservadoAnterior())
                .bind("reservadoDespues", movimiento.getStockReservadoPosterior())
                .bind("motivo", movimiento.getMotivo() == null ? "Ajuste manual" : movimiento.getMotivo());

        spec = movimiento.getOrden() == null
                ? spec.bindNull("orden", Long.class)
                : spec.bind("orden", movimiento.getOrden().getId());
        spec = movimiento.getDetalleOrden() == null
                ? spec.bindNull("detalle", Long.class)
                : spec.bind("detalle", movimiento.getDetalleOrden().getId());

        return spec.fetch().rowsUpdated().thenReturn(movimiento);
    }

    @Override
    public Flux<MovimientoInventario> listarPorProducto(Long productoId) {
        return db.sql("""
                SELECT id_movimiento_inventario, id_producto, id_usuario,
                       tipo_movimiento, cantidad,
                       stock_fisico_anterior, stock_fisico_posterior,
                       stock_reservado_anterior, stock_reservado_posterior,
                       motivo, fecha_movimiento
                FROM movimientos_inventario
                WHERE id_producto = :productoId
                ORDER BY fecha_movimiento DESC, id_movimiento_inventario DESC
                """)
                .bind("productoId", productoId)
                .map((row, metadata) -> MovimientoInventario.builder()
                        .id(row.get("id_movimiento_inventario", Long.class))
                        .producto(Producto.builder().id(row.get("id_producto", Long.class)).build())
                        .usuarioResponsable(Usuario.builder().id(row.get("id_usuario", Long.class)).build())
                        .tipoMovimiento(TipoMovimientoInventario.valueOf(row.get("tipo_movimiento", String.class)))
                        .cantidad(row.get("cantidad", Integer.class))
                        .stockFisicoAnterior(row.get("stock_fisico_anterior", Integer.class))
                        .stockFisicoPosterior(row.get("stock_fisico_posterior", Integer.class))
                        .stockReservadoAnterior(row.get("stock_reservado_anterior", Integer.class))
                        .stockReservadoPosterior(row.get("stock_reservado_posterior", Integer.class))
                        .motivo(row.get("motivo", String.class))
                        .fechaMovimiento(row.get("fecha_movimiento", LocalDateTime.class))
                        .build())
                .all();
    }
}
