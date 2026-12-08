package co.com.comercioelectronico.dominio.modelo;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Categoria {

    private Long id;
    private String nombre;
    private String descripcion;
    private Categoria categoriaPadre;
    private EstadoCategoria estado;
    private List<Categoria> subcategorias;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}
