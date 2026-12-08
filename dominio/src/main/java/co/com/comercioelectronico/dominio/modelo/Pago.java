package co.com.comercioelectronico.dominio.modelo;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Pago {

    private Long id;
    private Orden orden;
    private Usuario usuario;
    private MetodoPago metodoPago;
    private EstadoPago estado;
    private BigDecimal valor;
    private String referencia;
    private String observacion;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}
