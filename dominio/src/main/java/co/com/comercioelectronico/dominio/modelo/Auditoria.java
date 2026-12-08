package co.com.comercioelectronico.dominio.modelo;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Auditoria {

    private Long id;
    private Usuario usuario;
    private String accion;
    private String entidad;
    private String identificadorRegistro;
    private String datosAnterioresJson;
    private String datosNuevosJson;
    private String direccionIp;
    private LocalDateTime fechaEvento;
}
