package co.com.comercioelectronico.infraestructura.api.producto;

import co.com.comercioelectronico.aplicacion.producto.modelo.ActualizacionProducto;
import co.com.comercioelectronico.aplicacion.producto.modelo.FiltroProductos;
import co.com.comercioelectronico.aplicacion.producto.modelo.ProductoSolicitud;
import co.com.comercioelectronico.aplicacion.producto.puerto.entrada.GestionarProductoUseCase;
import co.com.comercioelectronico.dominio.modelo.Producto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/productos")
public class ProductoController {

    private final GestionarProductoUseCase productos;

    public ProductoController(GestionarProductoUseCase productos) {
        this.productos = productos;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ProductoResponse> crear(@Valid @RequestBody CrearProductoRequest request) {
        ProductoSolicitud solicitud = new ProductoSolicitud(
                request.sku(), request.nombre(), request.descripcion(),
                request.precioVenta(), request.categoriaId(), request.marcaId());
        return productos.crear(solicitud).map(ProductoResponse::desde);
    }

    @GetMapping("/{id}")
    public Mono<ProductoResponse> consultar(@PathVariable @Positive Long id) {
        return productos.consultar(id).map(ProductoResponse::desde);
    }

    @GetMapping
    public Mono<?> buscar(
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Long marcaId,
            @RequestParam(required = false) Long estadoId,
            @RequestParam(required = false) BigDecimal precioMinimo,
            @RequestParam(required = false) BigDecimal precioMaximo,
            @RequestParam(defaultValue = "nombre") String orden,
            @RequestParam(defaultValue = "asc") String direccion,
            @RequestParam(defaultValue = "0") @Min(0) int pagina,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int tamano) {

        FiltroProductos filtro = new FiltroProductos(texto, categoriaId, marcaId, estadoId,
                precioMinimo, precioMaximo, orden, direccion, pagina, tamano);
        return productos.buscar(filtro).map(resultado ->
                new ProductoPaginaResponse(
                        resultado.contenido().stream().map(ProductoResponse::desde).toList(),
                        resultado.pagina(), resultado.tamano(), resultado.totalElementos()));
    }

    @PutMapping("/{id}")
    public Mono<ProductoResponse> actualizar(
            @PathVariable @Positive Long id,
            @Valid @RequestBody ActualizarProductoRequest request) {
        ActualizacionProducto solicitud = new ActualizacionProducto(
                request.nombre(), request.descripcion(), request.precioVenta(),
                request.categoriaId(), request.marcaId());
        return productos.actualizar(id, solicitud).map(ProductoResponse::desde);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> desactivar(@PathVariable @Positive Long id) {
        return productos.desactivar(id);
    }

    public record CrearProductoRequest(
            @NotBlank @Size(max = 80) String sku,
            @NotBlank @Size(max = 180) String nombre,
            @Size(max = 10000) String descripcion,
            @NotNull @DecimalMin("0.00") @Digits(integer = 13, fraction = 2) BigDecimal precioVenta,
            @NotNull @Positive Long categoriaId,
            @NotNull @Positive Long marcaId) {}

    public record ActualizarProductoRequest(
            @NotBlank @Size(max = 180) String nombre,
            @Size(max = 10000) String descripcion,
            @NotNull @DecimalMin("0.00") @Digits(integer = 13, fraction = 2) BigDecimal precioVenta,
            @NotNull @Positive Long categoriaId,
            @NotNull @Positive Long marcaId) {}

    public record ProductoResponse(
            Long id, String sku, String nombre, String descripcion, BigDecimal precioVenta,
            Long categoriaId, String categoria, Long marcaId, String marca,
            String estado, java.time.LocalDateTime fechaCreacion,
            java.time.LocalDateTime fechaActualizacion) {
        static ProductoResponse desde(Producto p) {
            return new ProductoResponse(p.getId(), p.getSku(), p.getNombre(), p.getDescripcion(),
                    p.getPrecioVenta(),
                    p.getCategoria() == null ? null : p.getCategoria().getId(),
                    p.getCategoria() == null ? null : p.getCategoria().getNombre(),
                    p.getMarca() == null ? null : p.getMarca().getId(),
                    p.getMarca() == null ? null : p.getMarca().getNombre(),
                    p.getEstado() == null ? null : p.getEstado().getCodigo(),
                    p.getFechaCreacion(), p.getFechaActualizacion());
        }
    }

    public record ProductoPaginaResponse(
            java.util.List<ProductoResponse> contenido,
            int pagina, int tamano, long total) {}
}
