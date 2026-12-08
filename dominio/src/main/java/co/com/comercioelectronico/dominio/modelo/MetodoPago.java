package co.com.comercioelectronico.dominio.modelo;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MetodoPago {

    private Long id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private Boolean activo;
}
