package co.com.comercioelectronico.aplicacion.producto.puerto.salida;
import co.com.comercioelectronico.aplicacion.comun.modelo.Pagina;
import co.com.comercioelectronico.aplicacion.producto.modelo.FiltroProductos;
import co.com.comercioelectronico.dominio.modelo.Producto;
import reactor.core.publisher.Mono;
public interface ProductoRepositorioPort {
    Mono<Producto> guardar(Producto producto);
    Mono<Producto> buscarPorId(Long id);
    Mono<Producto> buscarPorSku(String sku);
    Mono<Pagina<Producto>> buscar(FiltroProductos filtro);
    Mono<Void> desactivar(Long id);
}
