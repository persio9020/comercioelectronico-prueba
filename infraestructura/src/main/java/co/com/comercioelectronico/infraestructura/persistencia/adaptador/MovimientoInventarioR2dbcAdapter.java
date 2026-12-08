package co.com.comercioelectronico.infraestructura.persistencia.adaptador;

import co.com.comercioelectronico.aplicacion.inventario.puerto.salida.MovimientoInventarioRepositorioPort;
import co.com.comercioelectronico.dominio.modelo.MovimientoInventario;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public class MovimientoInventarioR2dbcAdapter implements MovimientoInventarioRepositorioPort {
    private final DatabaseClient db;

    public MovimientoInventarioR2dbcAdapter(DatabaseClient db) {
        this.db = db;
    }

    @Override
    public Mono<MovimientoInventario> guardar(MovimientoInventario m) {
        var spec = db.sql("INSERT INTO movimientos_inventario(id_producto,id_usuario,id_orden,id_detalle_orden,tipo_movimiento,cantidad,stock_fisico_anterior,stock_fisico_posterior,stock_reservado_anterior,stock_reservado_posterior,motivo) VALUES(:producto,:usuario,:orden,:detalle,:tipo,:cantidad,:fisicoAntes,:fisicoDespues,:reservadoAntes,:reservadoDespues,:motivo)")
                .bind("producto", m.getProducto().getId()).bind("usuario", m.getUsuarioResponsable().getId())
                .bind("tipo", m.getTipoMovimiento().name()).bind("cantidad", m.getCantidad())
                .bind("fisicoAntes", m.getStockFisicoAnterior()).bind("fisicoDespues", m.getStockFisicoPosterior())
                .bind("reservadoAntes", m.getStockReservadoAnterior()).bind("reservadoDespues", m.getStockReservadoPosterior())
                .bind("motivo", m.getMotivo() == null ? "Ajuste manual" : m.getMotivo());
        if (m.getOrden() == null) spec = spec.bindNull("orden", Long.class);
        else spec = spec.bind("orden", m.getOrden().getId());
        if (m.getDetalleOrden() == null) spec = spec.bindNull("detalle", Long.class);
        else spec = spec.bind("detalle", m.getDetalleOrden().getId());
        return spec.fetch().rowsUpdated().thenReturn(m);
    }
}
