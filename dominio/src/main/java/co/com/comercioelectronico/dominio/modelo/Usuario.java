package co.com.comercioelectronico.dominio.modelo;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    private Long id;
    private String nombre;
    private String apellido;
    private String correoElectronico;
    private String contrasenaHash;
    private EstadoUsuario estado;
    private List<Rol> roles;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}
