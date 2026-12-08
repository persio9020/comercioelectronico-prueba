package co.com.comercioelectronico.dominio.modelo;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Inventario {

    private Long id;
    private Producto producto;
    private Integer stockActual;
    private Integer stockReservado;
    private LocalDateTime fechaActualizacion;
}
