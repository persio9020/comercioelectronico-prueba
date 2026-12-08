package co.com.comercioelectronico.dominio.modelo;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DetalleOrden {

    private Long id;
    private Orden orden;
    private Producto producto;
    private String skuProducto;
    private String nombreProducto;
    private Integer cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal porcentajeDescuento;
    private BigDecimal subtotal;
    private BigDecimal total;
}
