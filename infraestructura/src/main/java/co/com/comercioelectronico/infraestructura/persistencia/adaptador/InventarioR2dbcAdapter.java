package co.com.comercioelectronico.infraestructura.persistencia.adaptador;

import co.com.comercioelectronico.aplicacion.inventario.puerto.salida.InventarioRepositorioPort;
import co.com.comercioelectronico.dominio.modelo.*;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Repository
public class InventarioR2dbcAdapter implements InventarioRepositorioPort {
    private final DatabaseClient db;

    public InventarioR2dbcAdapter(DatabaseClient db) {
        this.db = db;
    }

    @Override
    public Mono<Inventario> buscarPorProducto(Long id) {
        return buscar(id, false);
    }

    @Override
    public Mono<Inventario> buscarPorProductoParaActualizar(Long id) {
        return buscar(id, true);
    }

    private Mono<Inventario> buscar(Long id, boolean bloquear) {
        String sql = "SELECT i.id_inventario,i.id_producto,i.stock_actual,i.stock_reservado,i.fecha_actualizacion FROM inventarios i WHERE i.id_producto=:id" + (bloquear ? " FOR UPDATE" : "");
        return db.sql(sql).bind("id", id).map((r, m) -> Inventario.builder().id(r.get("id_inventario", Long.class)).producto(Producto.builder().id(r.get("id_producto", Long.class)).build()).stockActual(r.get("stock_actual", Integer.class)).stockReservado(r.get("stock_reservado", Integer.class)).fechaActualizacion(r.get("fecha_actualizacion", LocalDateTime.class)).build()).one();
    }

    @Override
    public Mono<Inventario> crearInicial(Producto p) {
        return db.sql("INSERT INTO inventarios(id_producto,stock_actual,stock_reservado) VALUES(:id,0,0)").bind("id", p.getId()).fetch().rowsUpdated().then(buscarPorProducto(p.getId()));
    }

    @Override
    public Mono<Inventario> guardar(Inventario i) {
        return db.sql("UPDATE inventarios SET stock_actual=:actual,stock_reservado=:reservado,fecha_actualizacion=CURRENT_TIMESTAMP(6) WHERE id_inventario=:id").bind("actual", i.getStockActual()).bind("reservado", i.getStockReservado()).bind("id", i.getId()).fetch().rowsUpdated().thenReturn(i);
    }
}
