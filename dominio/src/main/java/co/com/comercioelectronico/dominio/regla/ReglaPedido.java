package co.com.comercioelectronico.dominio.regla;

import co.com.comercioelectronico.dominio.excepcion.EstadoOperacionInvalidoException;
import co.com.comercioelectronico.dominio.modelo.EstadoOrden;

import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class ReglaPedido {

    private static final String ESTADO_CANCELADA = "CANCELADA";

    private static final Map<String, Set<String>> TRANSICIONES_PERMITIDAS = Map.of(
            "PENDIENTE", Set.of("CONFIRMADA", ESTADO_CANCELADA),
            "CONFIRMADA", Set.of("EN_PREPARACION", ESTADO_CANCELADA),
            "EN_PREPARACION", Set.of("COMPLETADA"),
            "COMPLETADA", Set.of(),
            ESTADO_CANCELADA, Set.of()
    );

    public void validarTransicion(EstadoOrden estadoActual, EstadoOrden nuevoEstado) {
        Objects.requireNonNull(estadoActual, "El estado actual es obligatorio");
        Objects.requireNonNull(nuevoEstado, "El nuevo estado es obligatorio");

        String codigoActual = validarCodigo(estadoActual.getCodigo());
        String codigoNuevo = validarCodigo(nuevoEstado.getCodigo());

        Set<String> destinosPermitidos = TRANSICIONES_PERMITIDAS.get(codigoActual);

        if (destinosPermitidos == null || !destinosPermitidos.contains(codigoNuevo)) {
            throw new EstadoOperacionInvalidoException(
                    "No se permite cambiar el pedido de " + codigoActual + " a " + codigoNuevo);
        }
    }

    private String validarCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código del estado es obligatorio");
        }
        return codigo.trim().toUpperCase();
    }
}
