package co.com.comercioelectronico.infraestructura.api.pedido;

import co.com.comercioelectronico.aplicacion.pedido.modelo.CrearPedidoSolicitud;
import co.com.comercioelectronico.aplicacion.pedido.puerto.entrada.GestionarPedidoUseCase;
import co.com.comercioelectronico.dominio.modelo.Orden;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/pedidos")
public class PedidoController {
    private final GestionarPedidoUseCase pedidos;

    public PedidoController(GestionarPedidoUseCase pedidos) {
        this.pedidos = pedidos;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<PedidoResponse> crear(@AuthenticationPrincipal Long usuarioId,
                                      @Valid @RequestBody CrearPedidoRequest request) {
        var solicitud = new CrearPedidoSolicitud(request.destinatario(), request.telefono(), request.direccion(),
                request.complemento(), request.ciudad(), request.departamento(), request.codigoPostal(), request.pais(),
                request.productos().stream().map(p -> new CrearPedidoSolicitud.LineaPedidoSolicitud(p.productoId(), p.cantidad())).toList());
        return pedidos.crear(usuarioId, solicitud).map(PedidoResponse::desde);
    }

    @GetMapping("/{id}")
    public Mono<PedidoResponse> consultar(@PathVariable @Positive Long id,
                                          @AuthenticationPrincipal Long usuarioId, Authentication auth) {
        return pedidos.consultar(id, usuarioId, esAdmin(auth)).map(PedidoResponse::desde);
    }

    @GetMapping
    public Flux<PedidoResponse> listar(@AuthenticationPrincipal Long usuarioId, Authentication auth) {
        return pedidos.listar(usuarioId, esAdmin(auth)).map(PedidoResponse::desde);
    }

    @PostMapping("/{id}/confirmacion")
    public Mono<PedidoResponse> confirmar(@PathVariable @Positive Long id,
                                          @AuthenticationPrincipal Long usuarioId, Authentication auth) {
        return pedidos.confirmar(id, usuarioId, esAdmin(auth)).map(PedidoResponse::desde);
    }

    @PostMapping("/{id}/preparacion")
    public Mono<PedidoResponse> preparar(@PathVariable @Positive Long id,
                                         @AuthenticationPrincipal Long usuarioId, Authentication auth) {
        return pedidos.preparar(id, usuarioId, esAdmin(auth)).map(PedidoResponse::desde);
    }

    @PostMapping("/{id}/completado")
    public Mono<PedidoResponse> completar(@PathVariable @Positive Long id,
                                          @AuthenticationPrincipal Long usuarioId, Authentication auth) {
        return pedidos.completar(id, usuarioId, esAdmin(auth)).map(PedidoResponse::desde);
    }

    @PostMapping("/{id}/cancelacion")
    public Mono<PedidoResponse> cancelar(@PathVariable @Positive Long id,
                                         @AuthenticationPrincipal Long usuarioId, Authentication auth) {
        return pedidos.cancelar(id, usuarioId, esAdmin(auth)).map(PedidoResponse::desde);
    }

    private boolean esAdmin(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMINISTRADOR".equals(a.getAuthority()));
    }

    public record CrearPedidoRequest(
            @NotBlank @Size(max = 180) String destinatario,
            @Size(max = 30) String telefono,
            @NotBlank @Size(max = 255) String direccion,
            @Size(max = 255) String complemento,
            @NotBlank @Size(max = 100) String ciudad,
            @NotBlank @Size(max = 100) String departamento,
            @Size(max = 20) String codigoPostal,
            @Size(max = 80) String pais,
            @NotEmpty @Size(max = 50) List<@Valid LineaPedidoRequest> productos) {
    }

    public record LineaPedidoRequest(@NotNull @Positive Long productoId, @NotNull @Positive Integer cantidad) {
    }

    public record PedidoResponse(Long id, String numero, String estado, Long clienteId,
                                 String destinatario, String direccion, String ciudad, String departamento,
                                 BigDecimal subtotal, BigDecimal descuentoTotal, BigDecimal total,
                                 LocalDateTime fechaCreacion, LocalDateTime fechaActualizacion,
                                 List<DetalleResponse> detalles) {
        static PedidoResponse desde(Orden o) {
            List<DetalleResponse> ds = o.getDetalles() == null
                    ? List.of()
                    : o.getDetalles().stream().map(PedidoResponse::mapearDetalle).toList();
            String codigoEstado = o.getEstado() == null ? null : o.getEstado().getCodigo();
            return new PedidoResponse(o.getId(), o.getNumero(), codigoEstado,
                    o.getCliente() == null ? null : o.getCliente().getId(), o.getNombreDestinatario(), o.getDireccionEntrega(),
                    o.getCiudadEntrega(), o.getDepartamentoEntrega(), o.getSubtotal(), o.getDescuentoTotal(), o.getTotal(),
                    o.getFechaCreacion(), o.getFechaActualizacion(), ds);
        }

        private static DetalleResponse mapearDetalle(co.com.comercioelectronico.dominio.modelo.DetalleOrden detalle) {
            Long productoId = detalle.getProducto() == null ? null : detalle.getProducto().getId();
            return new DetalleResponse(detalle.getId(), productoId, detalle.getSkuProducto(),
                    detalle.getNombreProducto(), detalle.getCantidad(), detalle.getPrecioUnitario(),
                    detalle.getSubtotal(), detalle.getTotal());
        }
    }

    public record DetalleResponse(Long id, Long productoId, String sku, String nombre, Integer cantidad,
                                  BigDecimal precioUnitario, BigDecimal subtotal, BigDecimal total) {
    }
}
