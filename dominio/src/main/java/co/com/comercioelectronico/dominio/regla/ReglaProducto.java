package co.com.comercioelectronico.dominio.regla;

import co.com.comercioelectronico.dominio.excepcion.ReglaNegocioException;
import co.com.comercioelectronico.dominio.modelo.Producto;

import java.math.BigDecimal;

/**
 * Validaciones de negocio para la creación y actualización de productos.
 * Los límites de longitud corresponden a la estructura SQL v3.
 */
public class ReglaProducto {

    public void validarCreacion(Producto producto) {
        validar(producto);
    }

    public void validarActualizacion(Producto producto) {
        validar(producto);
    }

    private void validar(Producto producto) {
        if (producto == null) {
            throw new ReglaNegocioException("El producto es obligatorio");
        }

        validarTexto(producto.getSku(), "El SKU", 80);
        validarTexto(producto.getNombre(), "El nombre", 180);

        BigDecimal precio = producto.getPrecioVenta();
        if (precio == null || precio.compareTo(BigDecimal.ZERO) < 0) {
            throw new ReglaNegocioException(
                    "El precio de venta debe ser mayor o igual a cero");
        }
        if (precio.scale() > 2) {
            throw new ReglaNegocioException(
                    "El precio de venta admite máximo dos decimales");
        }

        if (producto.getCategoria() == null
                || producto.getCategoria().getId() == null) {
            throw new ReglaNegocioException(
                    "El producto debe tener una categoría válida");
        }

        if (producto.getMarca() == null
                || producto.getMarca().getId() == null) {
            throw new ReglaNegocioException(
                    "El producto debe tener una marca válida");
        }

        if (producto.getEstado() == null
                || producto.getEstado().getId() == null) {
            throw new ReglaNegocioException(
                    "El producto debe tener un estado válido");
        }
    }

    private void validarTexto(String valor, String campo, int longitudMaxima) {
        if (valor == null || valor.isBlank()) {
            throw new ReglaNegocioException(campo + " es obligatorio");
        }
        if (valor.length() > longitudMaxima) {
            throw new ReglaNegocioException(
                    campo + " no puede superar " + longitudMaxima + " caracteres");
        }
    }
}
