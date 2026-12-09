package co.com.comercioelectronico.infraestructura.persistencia.adaptador;

import co.com.comercioelectronico.aplicacion.inventario.puerto.salida.AuditoriaInventarioPort;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.Map;

@Repository
public class AuditoriaInventarioR2dbcAdapter implements AuditoriaInventarioPort {
    private static final String SQL_INSERT_AUDITORIA = """
            INSERT INTO auditoria (
                id_usuario, accion, entidad, identificador_registro,
                datos_anteriores, datos_nuevos
            ) VALUES (
                :actor, :accion, 'INVENTARIO', :registro,
                CAST(:anteriores AS JSON), CAST(:nuevos AS JSON)
            )
            """;


    private final DatabaseClient databaseClient;
    private final ObjectMapper objectMapper;

    public AuditoriaInventarioR2dbcAdapter(DatabaseClient databaseClient, ObjectMapper objectMapper) {
        this.databaseClient = databaseClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> registrar(Long usuarioActorId, Long productoId, String accion,
                                Map<String, Object> datosAnteriores, Map<String, Object> datosNuevos) {
        return Mono.defer(() -> {
            final String anteriores;
            final String nuevos;
            try {
                anteriores = datosAnteriores == null ? null : objectMapper.writeValueAsString(datosAnteriores);
                nuevos = datosNuevos == null ? null : objectMapper.writeValueAsString(datosNuevos);
            } catch (JsonProcessingException ex) {
                return Mono.error(new IllegalArgumentException(
                        "No fue posible serializar la auditoría de inventario", ex));
            }

            DatabaseClient.GenericExecuteSpec consulta = databaseClient.sql(SQL_INSERT_AUDITORIA)
                    .bind("accion", accion)
                    .bind("registro", productoId.toString());

            consulta = usuarioActorId == null
                    ? consulta.bindNull("actor", Long.class)
                    : consulta.bind("actor", usuarioActorId);
            consulta = anteriores == null
                    ? consulta.bindNull("anteriores", String.class)
                    : consulta.bind("anteriores", anteriores);
            consulta = nuevos == null
                    ? consulta.bindNull("nuevos", String.class)
                    : consulta.bind("nuevos", nuevos);

            return consulta.fetch().rowsUpdated().then();
        });
    }
}
