package co.com.comercioelectronico.infraestructura.persistencia.adaptador;

import co.com.comercioelectronico.aplicacion.comun.puerto.salida.TransaccionPort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;

import java.util.function.Supplier;

@Component
public class TransaccionR2dbcAdapter implements TransaccionPort {
    private final TransactionalOperator operador;

    public TransaccionR2dbcAdapter(TransactionalOperator operador) {
        this.operador = operador;
    }

    @Override
    public <T> Mono<T> ejecutar(Supplier<Mono<T>> operacion) {
        return Mono.defer(operacion).as(operador::transactional);
    }
}
