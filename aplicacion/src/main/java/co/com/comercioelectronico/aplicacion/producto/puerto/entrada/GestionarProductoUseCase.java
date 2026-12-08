package co.com.comercioelectronico.aplicacion.producto.puerto.entrada;

import co.com.comercioelectronico.aplicacion.comun.modelo.Pagina;
import co.com.comercioelectronico.aplicacion.producto.modelo.*;
import co.com.comercioelectronico.dominio.modelo.Producto;
import reactor.core.publisher.Mono;

public interface GestionarProductoUseCase {
    Mono<Producto> crear(Long usuarioActorId, ProductoSolicitud solicitud);
    Mono<Producto> consultar(Long id);
    Mono<Pagina<Producto>> buscar(FiltroProductos filtro);
    Mono<Producto> actualizar(Long usuarioActorId, Long id, ActualizacionProducto solicitud);
    Mono<Void> desactivar(Long usuarioActorId, Long id);
}
