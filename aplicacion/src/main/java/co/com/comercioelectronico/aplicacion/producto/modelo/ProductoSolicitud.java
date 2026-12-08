package co.com.comercioelectronico.aplicacion.producto.modelo;

import java.math.BigDecimal;

public record ProductoSolicitud(String sku, String nombre, String descripcion,
                                BigDecimal precioVenta, Long categoriaId, Long marcaId) { }
