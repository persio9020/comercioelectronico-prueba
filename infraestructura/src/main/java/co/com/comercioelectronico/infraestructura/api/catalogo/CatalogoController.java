package co.com.comercioelectronico.infraestructura.api.catalogo;

import co.com.comercioelectronico.aplicacion.catalogo.puerto.entrada.ConsultarCatalogosUseCase;
import co.com.comercioelectronico.dominio.modelo.Categoria;
import co.com.comercioelectronico.dominio.modelo.Marca;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;

/** Endpoints de solo lectura para los catálogos usados por el módulo de productos. */
@RestController
@RequestMapping("/api/v1")
public class CatalogoController {
    private final ConsultarCatalogosUseCase catalogos;

    public CatalogoController(ConsultarCatalogosUseCase catalogos) {
        this.catalogos = catalogos;
    }

    @GetMapping("/categorias")
    public Flux<CategoriaResponse> listarCategorias() {
        return catalogos.listarCategoriasActivas().map(CategoriaResponse::desde);
    }

    @GetMapping("/marcas")
    public Flux<MarcaResponse> listarMarcas() {
        return catalogos.listarMarcasActivas().map(MarcaResponse::desde);
    }

    public record CategoriaResponse(Long id, String nombre, String descripcion,
                                    Long estadoId, String estadoCodigo, String estadoNombre) {
        static CategoriaResponse desde(Categoria categoria) {
            return new CategoriaResponse(
                    categoria.getId(), categoria.getNombre(), categoria.getDescripcion(),
                    categoria.getEstado() == null ? null : categoria.getEstado().getId(),
                    categoria.getEstado() == null ? null : categoria.getEstado().getCodigo(),
                    categoria.getEstado() == null ? null : categoria.getEstado().getNombre());
        }
    }

    public record MarcaResponse(Long id, String nombre, String descripcion, Boolean activa) {
        static MarcaResponse desde(Marca marca) {
            return new MarcaResponse(marca.getId(), marca.getNombre(), marca.getDescripcion(), marca.getActiva());
        }
    }
}
