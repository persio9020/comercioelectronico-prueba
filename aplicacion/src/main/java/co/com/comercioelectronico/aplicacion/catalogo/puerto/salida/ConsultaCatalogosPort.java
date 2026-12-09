package co.com.comercioelectronico.aplicacion.catalogo.puerto.salida;

import co.com.comercioelectronico.dominio.modelo.Categoria;
import co.com.comercioelectronico.dominio.modelo.Marca;
import reactor.core.publisher.Flux;

/** Puerto de salida para consultar los catálogos persistidos. */
public interface ConsultaCatalogosPort {
    Flux<Categoria> listarCategoriasActivas();
    Flux<Marca> listarMarcasActivas();
}
