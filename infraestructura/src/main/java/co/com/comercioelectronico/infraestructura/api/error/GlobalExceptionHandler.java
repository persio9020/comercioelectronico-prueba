package co.com.comercioelectronico.infraestructura.api.error;

import co.com.comercioelectronico.dominio.excepcion.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.core.codec.DecodingException;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final ZoneId ZONA_HORARIA = ZoneId.of("America/Bogota");

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public Mono<ResponseEntity<ApiError>> noEncontrado(
            RecursoNoEncontradoException ex, ServerWebExchange exchange) {
        return respuesta(HttpStatus.NOT_FOUND, "RECURSO_NO_ENCONTRADO",
                ex.getMessage(), exchange, Map.of());
    }

    @ExceptionHandler({ReglaNegocioException.class, EstadoOperacionInvalidoException.class,
            StockInsuficienteException.class, IllegalArgumentException.class})
    public Mono<ResponseEntity<ApiError>> reglaNegocio(
            RuntimeException ex, ServerWebExchange exchange) {
        return respuesta(HttpStatus.BAD_REQUEST, "SOLICITUD_INVALIDA",
                ex.getMessage(), exchange, Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public Mono<ResponseEntity<ApiError>> conflicto(
            DataIntegrityViolationException ex, ServerWebExchange exchange) {
        return respuesta(HttpStatus.CONFLICT, "CONFLICTO_DE_INTEGRIDAD",
                "La operación entra en conflicto con los datos existentes.", exchange, Map.of());
    }

    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<ApiError>> validacion(
            WebExchangeBindException ex, ServerWebExchange exchange) {
        Map<String, String> detalles = new LinkedHashMap<>();
        ex.getFieldErrors().forEach(error ->
                detalles.put(error.getField(), error.getDefaultMessage()));
        return respuesta(HttpStatus.BAD_REQUEST, "ERROR_VALIDACION",
                "Hay campos que no cumplen las validaciones.", exchange, detalles);
    }

    @ExceptionHandler({ServerWebInputException.class, DecodingException.class})
    public Mono<ResponseEntity<ApiError>> entradaInvalida(
            Exception ex, ServerWebExchange exchange) {
        return respuesta(HttpStatus.BAD_REQUEST, "FORMATO_INVALIDO",
                "El cuerpo o los parámetros de la solicitud no tienen un formato válido.",
                exchange, Map.of());
    }

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public Mono<ResponseEntity<ApiError>> accesoDenegado(
            Exception ex, ServerWebExchange exchange) {
        return respuesta(HttpStatus.FORBIDDEN, "ACCESO_DENEGADO",
                "No tienes permisos para realizar esta operación.", exchange, Map.of());
    }

    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<ApiError>> inesperado(
            Exception ex, ServerWebExchange exchange) {
        return respuesta(HttpStatus.INTERNAL_SERVER_ERROR, "ERROR_INTERNO",
                "Ocurrió un error interno al procesar la solicitud.", exchange, Map.of());
    }

    private Mono<ResponseEntity<ApiError>> respuesta(
            HttpStatus status, String codigo, String mensaje,
            ServerWebExchange exchange, Map<String, String> detalles) {
        ApiError body = new ApiError(OffsetDateTime.now(ZONA_HORARIA), status.value(), codigo,
                mensaje == null ? status.getReasonPhrase() : mensaje,
                exchange.getRequest().getPath().value(), detalles);
        return Mono.just(ResponseEntity.status(status).body(body));
    }
}
