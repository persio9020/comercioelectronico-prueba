package co.com.comercioelectronico.dominio.modelo;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HistorialPrecioProducto {

    private Long id;
    private Producto producto;
    private Usuario usuarioResponsable;
    private BigDecimal precioAnterior;
    private BigDecimal precioNuevo;
    private LocalDateTime fechaCambio;
}
