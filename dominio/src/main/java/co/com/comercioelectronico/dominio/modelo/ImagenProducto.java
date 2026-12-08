package co.com.comercioelectronico.dominio.modelo;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImagenProducto {

    private Long id;
    private Producto producto;
    private String url;
    private String textoAlternativo;
    private Boolean principal;
    private Integer ordenVisualizacion;
    private Boolean activa;
    private LocalDateTime fechaCreacion;
}
