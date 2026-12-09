package co.com.comercioelectronico.aplicacion.catalogo.caso_uso;

import co.com.comercioelectronico.aplicacion.catalogo.puerto.entrada.ConsultarCatalogosUseCase;
import co.com.comercioelectronico.aplicacion.catalogo.puerto.salida.ConsultaCatalogosPort;
import co.com.comercioelectronico.dominio.modelo.Categoria;
import co.com.comercioelectronico.dominio.modelo.Marca;
import reactor.core.publisher.Flux;

import java.util.Objects;

/** Implementación del caso de uso de consulta de categorías y marcas. */
public class ConsultarCatalogos implements ConsultarCatalogosUseCase {
    private final ConsultaCatalogosPort catalogos;

    public ConsultarCatalogos(ConsultaCatalogosPort catalogos) {
        this.catalogos = Objects.requireNonNull(catalogos, "El puerto de consulta de catálogos es obligatorio.");
    }

    @Override
    public Flux<Categoria> listarCategoriasActivas() {
        return catalogos.listarCategoriasActivas();
    }

    @Override
    public Flux<Marca> listarMarcasActivas() {
        return catalogos.listarMarcasActivas();
    }
}
