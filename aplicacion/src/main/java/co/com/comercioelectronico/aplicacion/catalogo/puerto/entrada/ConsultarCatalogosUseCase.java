package co.com.comercioelectronico.aplicacion.catalogo.puerto.entrada;

import co.com.comercioelectronico.dominio.modelo.Categoria;
import co.com.comercioelectronico.dominio.modelo.Marca;
import reactor.core.publisher.Flux;

/** Caso de uso de consulta de catálogos disponibles para los productos. */
public interface ConsultarCatalogosUseCase {
    Flux<Categoria> listarCategoriasActivas();
    Flux<Marca> listarMarcasActivas();
}
