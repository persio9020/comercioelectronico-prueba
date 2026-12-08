package co.com.comercioelectronico.aplicacion.inventario.puerto.salida;

import co.com.comercioelectronico.dominio.modelo.Inventario;
import co.com.comercioelectronico.dominio.modelo.Producto;
import reactor.core.publisher.Mono;

public interface InventarioRepositorioPort {
    Mono<Inventario> buscarPorProducto(Long productoId);

    Mono<Inventario> buscarPorProductoParaActualizar(Long productoId);

    Mono<Inventario> crearInicial(Producto producto);

    Mono<Inventario> guardar(Inventario inventario);
}
