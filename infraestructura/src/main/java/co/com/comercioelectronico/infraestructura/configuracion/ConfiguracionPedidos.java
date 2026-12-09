package co.com.comercioelectronico.infraestructura.configuracion;
import co.com.comercioelectronico.aplicacion.pedido.caso_uso.GestionarPedido;
import co.com.comercioelectronico.aplicacion.pedido.puerto.entrada.GestionarPedidoUseCase;
import co.com.comercioelectronico.aplicacion.pedido.puerto.salida.PedidoRepositorioPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
public class ConfiguracionPedidos {
 @Bean
 GestionarPedidoUseCase gestionarPedido(PedidoRepositorioPort pedidos) {
  return new GestionarPedido(pedidos);
 }
}
