package co.com.comercioelectronico.infraestructura.api.error;

import java.time.OffsetDateTime;
import java.util.Map;

public record ApiError(
        OffsetDateTime fecha,
        int estado,
        String codigo,
        String mensaje,
        String ruta,
        Map<String, String> detalles) {}
