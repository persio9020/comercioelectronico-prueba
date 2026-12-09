package co.com.comercioelectronico.infraestructura.configuracion;

import co.com.comercioelectronico.aplicacion.comun.puerto.salida.TransaccionPort;
import co.com.comercioelectronico.aplicacion.catalogo.caso_uso.ConsultarCatalogos;
import co.com.comercioelectronico.aplicacion.catalogo.puerto.entrada.ConsultarCatalogosUseCase;
import co.com.comercioelectronico.aplicacion.catalogo.puerto.salida.ConsultaCatalogosPort;
import co.com.comercioelectronico.aplicacion.inventario.caso_uso.GestionarInventario;
import co.com.comercioelectronico.aplicacion.inventario.puerto.salida.*;
import co.com.comercioelectronico.aplicacion.producto.caso_uso.GestionarProducto;
import co.com.comercioelectronico.aplicacion.producto.puerto.salida.*;
import co.com.comercioelectronico.dominio.regla.ReglaProducto;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfiguracionProductosInventario {

    @Bean
    ConsultarCatalogosUseCase consultarCatalogosUseCase(ConsultaCatalogosPort catalogos) {
        return new ConsultarCatalogos(catalogos);
    }

    @Bean
    ReglaProducto reglaProducto() {
        return new ReglaProducto();
    }

    @Bean
    GestionarProducto gestionarProducto(
            ProductoRepositorioPort productos,
            CatalogoProductoPort catalogos,
            InventarioRepositorioPort inventarios,
            TransaccionPort transacciones,
            AuditoriaProductoPort auditoria,
            ReglaProducto regla) {
        return new GestionarProducto(
                productos, catalogos, inventarios, transacciones, auditoria, regla);
    }

    @Bean
    GestionarInventario gestionarInventario(
            InventarioRepositorioPort inventarios,
            MovimientoInventarioRepositorioPort movimientos,
            ProductoRepositorioPort productos,
            UsuarioResponsablePort usuarios,
            AuditoriaInventarioPort auditoria,
            TransaccionPort transacciones) {
        return new GestionarInventario(
                inventarios, movimientos, productos, usuarios, auditoria, transacciones);
    }
}
