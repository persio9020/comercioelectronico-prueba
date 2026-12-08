package co.com.comercioelectronico.dominio.modelo;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EstadoUsuario {

    private Long id;
    private String codigo;
    private String nombre;
    private String descripcion;
}
