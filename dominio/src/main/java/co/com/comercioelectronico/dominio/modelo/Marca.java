package co.com.comercioelectronico.dominio.modelo;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Marca {

    private Long id;
    private String nombre;
    private String descripcion;
    private Boolean activa;
    private LocalDateTime fechaCreacion;
}
