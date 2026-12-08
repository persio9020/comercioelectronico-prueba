package co.com.comercioelectronico.infraestructura.api.autenticacion;

import co.com.comercioelectronico.aplicacion.autenticacion.modelo.*;
import co.com.comercioelectronico.aplicacion.autenticacion.puerto.entrada.AutenticarUsuarioUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@RestController
@RequestMapping("/api/v1/auth")
public class AutenticacionController {
    private final AutenticarUsuarioUseCase autenticacion;

    public AutenticacionController(AutenticarUsuarioUseCase autenticacion) {
        this.autenticacion = autenticacion;
    }

    @PostMapping("/login")
    public Mono<SesionAutenticada> login(@Valid @RequestBody LoginRequest request) {
        return Mono.fromCallable(() -> autenticacion.ejecutar(new CredencialesAcceso(request.correoElectronico(), request.contrasena()))).subscribeOn(Schedulers.boundedElastic());
    }

    public record LoginRequest(@NotBlank @Email String correoElectronico, @NotBlank String contrasena) {
    }
}
