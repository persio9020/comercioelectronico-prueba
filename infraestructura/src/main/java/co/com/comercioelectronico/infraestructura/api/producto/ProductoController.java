package co.com.comercioelectronico.infraestructura.api.producto;

import co.com.comercioelectronico.aplicacion.producto.modelo.ActualizacionProducto;
import co.com.comercioelectronico.aplicacion.producto.modelo.FiltroProductos;
import co.com.comercioelectronico.aplicacion.producto.modelo.ProductoSolicitud;
import co.com.comercioelectronico.aplicacion.producto.puerto.entrada.GestionarProductoUseCase;
import co.com.comercioelectronico.dominio.modelo.Producto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/productos")
public class ProductoController {

    private final GestionarProductoUseCase productos;

    public ProductoController(GestionarProductoUseCase productos) {
        this.productos = productos;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ProductoResponse> crear(
            @AuthenticationPrincipal Long usuarioActorId,
            @Valid @RequestBody CrearProductoRequest request) {

        ProductoSolicitud solicitud = new ProductoSolicitud(
                request.sku(), request.nombre(), request.descripcion(),
                request.precioVenta(), request.categoriaId(), request.marcaId());

        return productos.crear(usuarioActorId, solicitud).map(ProductoResponse::desde);
    }

    @GetMapping("/{id}")
    public Mono<ProductoResponse> consultar(@PathVariable @Positive Long id) {
        return productos.consultar(id).map(ProductoResponse::desde);
    }

    @GetMapping
    public Mono<ProductoPaginaResponse> buscar(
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

        FiltroProductos filtro = new FiltroProductos(
                texto, categoriaId, marcaId, estadoId,
                precioMinimo, precioMaximo, orden, direccion, pagina, tamano);

        return productos.buscar(filtro).map(resultado ->
                new ProductoPaginaResponse(
                        resultado.contenido().stream().map(ProductoResponse::desde).toList(),
                        resultado.pagina(), resultado.tamano(), resultado.totalElementos()));
    }

    @PutMapping("/{id}")
    public Mono<ProductoResponse> actualizar(
            @AuthenticationPrincipal Long usuarioActorId,
            @PathVariable @Positive Long id,
            @Valid @RequestBody ActualizarProductoRequest request) {

        ActualizacionProducto solicitud = new ActualizacionProducto(
                request.sku(), request.nombre(), request.descripcion(),
                request.precioVenta(), request.categoriaId(), request.marcaId());

        return productos.actualizar(usuarioActorId, id, solicitud)
                .map(ProductoResponse::desde);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> desactivar(
            @AuthenticationPrincipal Long usuarioActorId,
            @PathVariable @Positive Long id) {
        return productos.desactivar(usuarioActorId, id);
    }

    public record CrearProductoRequest(
            @NotBlank @Size(max = 80) String sku,
            @NotBlank @Size(max = 180) String nombre,
            @Size(max = 10000) String descripcion,
            @NotNull @DecimalMin("0.00") @Digits(integer = 13, fraction = 2) BigDecimal precioVenta,
            @NotNull @Positive Long categoriaId,
            @NotNull @Positive Long marcaId) {
    }

    public record ActualizarProductoRequest(
            @NotBlank @Size(max = 80) String sku,
            @NotBlank @Size(max = 180) String nombre,
            @Size(max = 10000) String descripcion,
            @NotNull @DecimalMin("0.00") @Digits(integer = 13, fraction = 2) BigDecimal precioVenta,
            @NotNull @Positive Long categoriaId,
            @NotNull @Positive Long marcaId) {
    }

    public record ProductoResponse(
            Long id,
            String sku,
            String nombre,
            String descripcion,
            BigDecimal precioVenta,
            Long categoriaId,
            String categoria,
            Long marcaId,
            String marca,
            String estado,
            java.time.LocalDateTime fechaCreacion,
            java.time.LocalDateTime fechaActualizacion) {

        static ProductoResponse desde(Producto producto) {
            return new ProductoResponse(
                    producto.getId(),
                    producto.getSku(),
                    producto.getNombre(),
                    producto.getDescripcion(),
                    producto.getPrecioVenta(),
                    producto.getCategoria() == null ? null : producto.getCategoria().getId(),
                    producto.getCategoria() == null ? null : producto.getCategoria().getNombre(),
                    producto.getMarca() == null ? null : producto.getMarca().getId(),
                    producto.getMarca() == null ? null : producto.getMarca().getNombre(),
                    producto.getEstado() == null ? null : producto.getEstado().getCodigo(),
                    producto.getFechaCreacion(),
                    producto.getFechaActualizacion());
        }
    }

    public record ProductoPaginaResponse(
            List<ProductoResponse> contenido,
            int pagina,
            int tamano,
            long totalElementos) {
    }
}
