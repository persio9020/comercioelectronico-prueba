package co.com.comercioelectronico.dominio.modelo;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioRol {

    private Long id;
    private Long usuarioId;
    private Long rolId;
    private LocalDateTime fechaAsignacion;
}
