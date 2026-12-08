package co.com.comercioelectronico.dominio.modelo;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DetalleCarrito {

    private Long id;
    private Carrito carrito;
    private Producto producto;
    private Integer cantidad;
    private BigDecimal precioReferencia;
}
