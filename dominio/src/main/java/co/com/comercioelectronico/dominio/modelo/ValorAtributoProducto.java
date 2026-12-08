package co.com.comercioelectronico.dominio.modelo;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValorAtributoProducto {

    private Long id;
    private Producto producto;
    private AtributoProducto atributo;
    private String valorTexto;
    private BigDecimal valorNumerico;
    private Boolean valorBooleano;
}
