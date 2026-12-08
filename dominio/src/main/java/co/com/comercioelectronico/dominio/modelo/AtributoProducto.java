package co.com.comercioelectronico.dominio.modelo;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AtributoProducto {

    private Long id;
    private Categoria categoria;
    private String nombre;
    private String tipoDato;
    private String unidadMedida;
    private Boolean obligatorio;
    private Boolean activo;
}
