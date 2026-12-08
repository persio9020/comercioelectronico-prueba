package co.com.comercioelectronico.dominio.modelo;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DescuentoAplicado {

    private Long id;
    private Orden orden;
    private ReglaDescuento reglaDescuento;
    private String tipoDescuento;
    private BigDecimal porcentajeAplicado;
    private BigDecimal valorDescontado;
    private LocalDateTime fechaAplicacion;
}
