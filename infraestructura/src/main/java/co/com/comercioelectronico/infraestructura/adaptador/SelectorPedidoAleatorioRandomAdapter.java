package co.com.comercioelectronico.infraestructura.adaptador;

import co.com.comercioelectronico.aplicacion.pedido.puerto.salida.SelectorPedidoAleatorioPort;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

/** Selecciona automáticamente aproximadamente la mitad de los pedidos elegibles. */
@Component
public class SelectorPedidoAleatorioRandomAdapter implements SelectorPedidoAleatorioPort {

    @Override
    public boolean seleccionarPedidoConDescuentoAleatorio() {
        return ThreadLocalRandom.current().nextBoolean();
    }
}
