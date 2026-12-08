package co.com.comercioelectronico.infraestructura.api.usuario;

import co.com.comercioelectronico.aplicacion.usuario.modelo.*;
import co.com.comercioelectronico.aplicacion.usuario.puerto.entrada.*;
import co.com.comercioelectronico.aplicacion.comun.modelo.Pagina;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {
    private final RegistrarUsuarioUseCase registro;
    private final AdministrarUsuarioUseCase usuarios;

    public UsuarioController(RegistrarUsuarioUseCase registro, AdministrarUsuarioUseCase usuarios) {
        this.registro = registro;
        this.usuarios = usuarios;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<UsuarioResumen> registrar(@Valid @RequestBody RegistroRequest r) {
        return Mono.fromCallable(() -> registro.ejecutar(new RegistroUsuario(r.nombre(), r.apellido(), r.correoElectronico(), r.contrasena()))).subscribeOn(Schedulers.boundedElastic());
    }

    @GetMapping("/me/roles")
    public Mono<java.util.List<String>> misRoles(@AuthenticationPrincipal Long actor) {
        return Mono.fromCallable(() -> usuarios.consultarMisRoles(actor)).subscribeOn(Schedulers.boundedElastic());
    }

    @GetMapping("/{id}")
    public Mono<UsuarioResumen> consultar(@AuthenticationPrincipal Long actor, @PathVariable @Positive Long id) {
        return Mono.fromCallable(() -> usuarios.consultarPorId(actor, id)).subscribeOn(Schedulers.boundedElastic());
    }

    @GetMapping
    public Mono<Pagina<UsuarioResumen>> listar(@AuthenticationPrincipal Long actor, @RequestParam(required = false) String texto, @RequestParam(required = false) String estado, @RequestParam(defaultValue = "0") @Min(0) int pagina, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int tamano) {
        return Mono.fromCallable(() -> usuarios.listar(actor, new FiltroUsuarios(texto, estado, pagina, tamano))).subscribeOn(Schedulers.boundedElastic());
    }

    @PutMapping("/{id}")
    public Mono<UsuarioResumen> actualizar(@AuthenticationPrincipal Long actor, @PathVariable @Positive Long id, @Valid @RequestBody ActualizarUsuarioRequest r) {
        return Mono.fromCallable(() -> usuarios.actualizar(actor, id, new ActualizacionUsuario(r.nombre(), r.apellido(), r.correoElectronico()))).subscribeOn(Schedulers.boundedElastic());
    }

    @DeleteMapping("/{id}")
    public Mono<UsuarioResumen> desactivar(@AuthenticationPrincipal Long actor, @PathVariable @Positive Long id) {
        return Mono.fromCallable(() -> usuarios.cambiarEstado(actor, id, "INACTIVO")).subscribeOn(Schedulers.boundedElastic());
    }

    @PatchMapping("/{id}/estado")
    public Mono<UsuarioResumen> cambiarEstado(@AuthenticationPrincipal Long actor, @PathVariable @Positive Long id, @Valid @RequestBody EstadoRequest r) {
        return Mono.fromCallable(() -> usuarios.cambiarEstado(actor, id, r.codigoEstado())).subscribeOn(Schedulers.boundedElastic());
    }

    @PatchMapping("/{id}/roles")
    public Mono<UsuarioResumen> asignarRol(@AuthenticationPrincipal Long actor, @PathVariable @Positive Long id, @Valid @RequestBody RolRequest r) {
        return Mono.fromCallable(() -> usuarios.asignarRol(actor, id, r.nombreRol())).subscribeOn(Schedulers.boundedElastic());
    }

    public record RegistroRequest(@NotBlank @Size(max = 120) String nombre, @NotBlank @Size(max = 120) String apellido,
                                  @NotBlank @Email @Size(max = 190) String correoElectronico,
                                  @NotBlank @Size(min = 8, max = 72) String contrasena) {
    }

    public record ActualizarUsuarioRequest(@NotBlank @Size(max = 120) String nombre,
                                           @NotBlank @Size(max = 120) String apellido,
                                           @NotBlank @Email @Size(max = 190) String correoElectronico) {
    }

    public record EstadoRequest(@NotBlank String codigoEstado) {
    }

    public record RolRequest(@NotBlank String nombreRol) {
    }
}
