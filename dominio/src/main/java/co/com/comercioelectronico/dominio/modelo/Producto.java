package co.com.comercioelectronico.dominio.modelo;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Producto {

    private Long id;
    private String sku;
    private String nombre;
    private String descripcion;
    private BigDecimal precioVenta;
    private Categoria categoria;
    private Marca marca;
    private EstadoProducto estado;
    private List<ImagenProducto> imagenes;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}
