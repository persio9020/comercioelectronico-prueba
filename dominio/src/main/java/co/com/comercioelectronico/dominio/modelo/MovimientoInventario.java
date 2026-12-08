package co.com.comercioelectronico.dominio.modelo;

import co.com.comercioelectronico.dominio.enumeracion.TipoMovimientoInventario;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoInventario {

    private Long id;
    private Producto producto;
    private Usuario usuarioResponsable;
    private Orden orden;
    private DetalleOrden detalleOrden;
    private TipoMovimientoInventario tipoMovimiento;
    private Integer cantidad;
    private Integer stockFisicoAnterior;
    private Integer stockFisicoPosterior;
    private Integer stockReservadoAnterior;
    private Integer stockReservadoPosterior;
    private String motivo;
    private LocalDateTime fechaMovimiento;
}
