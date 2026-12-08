package co.com.comercioelectronico.infraestructura.configuracion;

import co.com.comercioelectronico.aplicacion.producto.caso_uso.GestionarProducto;
import co.com.comercioelectronico.aplicacion.producto.puerto.salida.*;
import co.com.comercioelectronico.aplicacion.inventario.caso_uso.GestionarInventario;
import co.com.comercioelectronico.aplicacion.inventario.puerto.salida.*;
import co.com.comercioelectronico.aplicacion.comun.puerto.salida.TransaccionPort;
import co.com.comercioelectronico.dominio.regla.ReglaProducto;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfiguracionProductosInventario {
    @Bean
    ReglaProducto reglaProducto() {
        return new ReglaProducto();
    }

    @Bean
    GestionarProducto gestionarProducto(ProductoRepositorioPort p, CatalogoProductoPort c, InventarioRepositorioPort i, TransaccionPort t, ReglaProducto r) {
        return new GestionarProducto(p, c, i, t, r);
    }

    @Bean
    GestionarInventario gestionarInventario(InventarioRepositorioPort i, MovimientoInventarioRepositorioPort m, ProductoRepositorioPort p, UsuarioResponsablePort u, TransaccionPort t) {
        return new GestionarInventario(i, m, p, u, t);
    }
}
