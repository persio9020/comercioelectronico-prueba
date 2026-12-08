package co.com.comercioelectronico.dominio.modelo;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReglaDescuento {

    private Long id;
    private String nombre;
    private String descripcion;
    private BigDecimal porcentaje;
    private Integer prioridad;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private Boolean activa;
}
