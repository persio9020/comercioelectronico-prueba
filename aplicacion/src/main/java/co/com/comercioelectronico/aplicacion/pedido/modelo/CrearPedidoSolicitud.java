package co.com.comercioelectronico.aplicacion.pedido.modelo;

import java.util.List;

public record CrearPedidoSolicitud(String destinatario, String telefono, String direccion,
                                   String complemento, String ciudad, String departamento, String codigoPostal,
                                   String pais,
                                   List<LineaPedidoSolicitud> productos) {
    public record LineaPedidoSolicitud(Long productoId, Integer cantidad) {
    }
}
