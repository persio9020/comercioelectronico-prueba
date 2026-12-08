package co.com.comercioelectronico.aplicacion.producto.puerto.salida;

import co.com.comercioelectronico.dominio.modelo.Categoria;
import co.com.comercioelectronico.dominio.modelo.Marca;
import co.com.comercioelectronico.dominio.modelo.EstadoProducto;
import reactor.core.publisher.Mono;

public interface CatalogoProductoPort {
    Mono<Categoria> buscarCategoriaActiva(Long id);
    Mono<Marca> buscarMarcaActiva(Long id);
    Mono<EstadoProducto> buscarEstadoPorCodigo(String codigo);
}
