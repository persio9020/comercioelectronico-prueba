package co.com.comercioelectronico.aplicacion.comun.puerto.salida;
import reactor.core.publisher.Mono;
import java.util.function.Supplier;
public interface TransaccionPort {
    <T> Mono<T> ejecutar(Supplier<Mono<T>> operacion);
}
