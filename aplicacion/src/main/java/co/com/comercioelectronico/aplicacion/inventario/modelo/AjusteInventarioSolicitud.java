package co.com.comercioelectronico.aplicacion.inventario.modelo;

import co.com.comercioelectronico.dominio.enumeracion.TipoMovimientoInventario;

public record AjusteInventarioSolicitud(Long productoId, Long usuarioResponsableId,
                                        TipoMovimientoInventario tipoMovimiento,
                                        Integer cantidad, String motivo) {
}
