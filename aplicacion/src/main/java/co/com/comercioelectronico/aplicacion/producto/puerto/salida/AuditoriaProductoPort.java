package co.com.comercioelectronico.aplicacion.producto.puerto.salida;

import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * Puerto reactivo para registrar la trazabilidad de operaciones sobre productos.
 */
public interface AuditoriaProductoPort {
    Mono<Void> registrar(
            Long usuarioActorId,
            String accion,
            Long productoId,
            Map<String, Object> datosAnteriores,
            Map<String, Object> datosNuevos);
}
