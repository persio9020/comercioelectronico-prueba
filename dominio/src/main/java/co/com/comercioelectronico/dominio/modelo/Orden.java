package co.com.comercioelectronico.dominio.modelo;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Orden {

    private Long id;
    private String numero;
    private Usuario cliente;
    private EstadoOrden estado;
    private List<DetalleOrden> detalles;
    private List<Pago> pagos;
    private String nombreDestinatario;
    private String telefonoEntrega;
    private String direccionEntrega;
    private String ciudadEntrega;
    private String departamentoEntrega;
    private BigDecimal subtotal;
    private BigDecimal descuentoTotal;
    private BigDecimal total;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}
