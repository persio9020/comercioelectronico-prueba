package co.com.comercioelectronico.dominio.modelo;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DireccionCliente {

    private Long id;
    private Usuario usuario;
    private String nombreDestinatario;
    private String telefono;
    private String direccion;
    private String complemento;
    private String ciudad;
    private String departamento;
    private String codigoPostal;
    private Boolean predeterminada;
    private Boolean activa;
    private LocalDateTime fechaCreacion;
}
