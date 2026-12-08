package co.com.comercioelectronico.dominio.modelo;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfiguracionSistema {

    private Long id;
    private String clave;
    private String valor;
    private String descripcion;
    private LocalDateTime fechaActualizacion;
}
