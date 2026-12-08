package co.com.comercioelectronico.infraestructura.api.inventario;

import co.com.comercioelectronico.aplicacion.inventario.modelo.AjusteInventarioSolicitud;
import co.com.comercioelectronico.aplicacion.inventario.puerto.entrada.GestionarInventarioUseCase;
import co.com.comercioelectronico.dominio.enumeracion.TipoMovimientoInventario;
import co.com.comercioelectronico.dominio.modelo.Inventario;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/productos/{productoId}/inventario")
public class InventarioController {

    private final GestionarInventarioUseCase inventario;

    public InventarioController(GestionarInventarioUseCase inventario) {
        this.inventario = inventario;
    }

    @GetMapping
    public Mono<InventarioResponse> consultar(@PathVariable @Positive Long productoId) {
        return inventario.consultarPorProducto(productoId).map(InventarioResponse::desde);
    }

    @PostMapping("/ajustes")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<InventarioResponse> ajustar(
            @PathVariable @Positive Long productoId,
            @Valid @RequestBody AjusteRequest request,
            @AuthenticationPrincipal Long usuarioAutenticadoId) {

        if (usuarioAutenticadoId == null) {
            return Mono.error(new org.springframework.security.access.AccessDeniedException(
                    "Se requiere una sesión autenticada para ajustar inventario"));
        }

        AjusteInventarioSolicitud solicitud = new AjusteInventarioSolicitud(
                productoId, usuarioAutenticadoId, request.tipoMovimiento(),
                request.cantidad(), request.motivo());
        return inventario.ajustar(solicitud).map(InventarioResponse::desde);
    }

    public record AjusteRequest(
            @NotNull TipoMovimientoInventario tipoMovimiento,
            @NotNull @Positive Integer cantidad,
            @Size(max = 255) String motivo) {}

    public record InventarioResponse(
            Long productoId, Integer stockActual, Integer stockReservado,
            Integer stockDisponible, java.time.LocalDateTime fechaActualizacion) {
        static InventarioResponse desde(Inventario i) {
            int actual = i.getStockActual() == null ? 0 : i.getStockActual();
            int reservado = i.getStockReservado() == null ? 0 : i.getStockReservado();
            return new InventarioResponse(
                    i.getProducto() == null ? null : i.getProducto().getId(),
                    actual, reservado, actual - reservado, i.getFechaActualizacion());
        }
    }
}
