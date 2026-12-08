package co.com.comercioelectronico.infraestructura.api.inventario;

import co.com.comercioelectronico.aplicacion.inventario.modelo.AjusteInventarioSolicitud;
import co.com.comercioelectronico.aplicacion.inventario.puerto.entrada.GestionarInventarioUseCase;
import co.com.comercioelectronico.dominio.enumeracion.TipoMovimientoInventario;
import co.com.comercioelectronico.dominio.modelo.Inventario;
import co.com.comercioelectronico.dominio.modelo.MovimientoInventario;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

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

    @GetMapping("/movimientos")
    public Flux<MovimientoResponse> listarMovimientos(@PathVariable @Positive Long productoId) {
        return inventario.listarMovimientos(productoId).map(MovimientoResponse::desde);
    }

    public record AjusteRequest(
            @NotNull TipoMovimientoInventario tipoMovimiento,
            @NotNull @Positive Integer cantidad,
            @Size(max = 255) String motivo) {}

    public record InventarioResponse(
            Long productoId, Integer stockActual, Integer stockReservado,
            Integer stockDisponible, LocalDateTime fechaActualizacion) {
        static InventarioResponse desde(Inventario i) {
            int actual = i.getStockActual() == null ? 0 : i.getStockActual();
            int reservado = i.getStockReservado() == null ? 0 : i.getStockReservado();
            return new InventarioResponse(
                    i.getProducto() == null ? null : i.getProducto().getId(),
                    actual, reservado, actual - reservado, i.getFechaActualizacion());
        }
    }

    public record MovimientoResponse(
            Long id,
            Long productoId,
            Long usuarioResponsableId,
            String tipoMovimiento,
            Integer cantidad,
            Integer stockFisicoAnterior,
            Integer stockFisicoPosterior,
            Integer stockReservadoAnterior,
            Integer stockReservadoPosterior,
            String motivo,
            LocalDateTime fechaMovimiento) {
        static MovimientoResponse desde(MovimientoInventario m) {
            return new MovimientoResponse(
                    m.getId(),
                    m.getProducto() == null ? null : m.getProducto().getId(),
                    m.getUsuarioResponsable() == null ? null : m.getUsuarioResponsable().getId(),
                    m.getTipoMovimiento().name(),
                    m.getCantidad(),
                    m.getStockFisicoAnterior(),
                    m.getStockFisicoPosterior(),
                    m.getStockReservadoAnterior(),
                    m.getStockReservadoPosterior(),
                    m.getMotivo(),
                    m.getFechaMovimiento());
        }
    }
}
