package co.com.comercioelectronico.aplicacion.inventario.puerto.salida;

import reactor.core.publisher.Mono;

import java.util.Map;

/** Puerto de salida para la auditoría de operaciones de inventario. */
public interface AuditoriaInventarioPort {
    Mono<Void> registrar(
            Long usuarioActorId,
            Long productoId,
            String accion,
            Map<String, Object> datosAnteriores,
            Map<String, Object> datosNuevos);
}
