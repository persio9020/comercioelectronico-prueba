package co.com.comercioelectronico.infraestructura.persistencia.adaptador;

import co.com.comercioelectronico.aplicacion.producto.puerto.salida.AuditoriaProductoPort;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.Map;

@Repository
public class AuditoriaProductoR2dbcAdapter implements AuditoriaProductoPort {

    private final DatabaseClient databaseClient;

    public AuditoriaProductoR2dbcAdapter(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    @Override
    public Mono<Void> registrar(
            Long usuarioActorId,
            String accion,
            Long productoId,
            Map<String, Object> datosAnteriores,
            Map<String, Object> datosNuevos) {

        return Mono.defer(() -> {
            String anteriores = serializar(datosAnteriores);
            String nuevos = serializar(datosNuevos);

            DatabaseClient.GenericExecuteSpec consulta = databaseClient.sql(
                    """
                    INSERT INTO auditoria (
                        id_usuario, accion, entidad, identificador_registro,
                        datos_anteriores, datos_nuevos
                    ) VALUES (
                        :actor, :accion, 'PRODUCTO', :registro,
                        CAST(:anteriores AS JSON), CAST(:nuevos AS JSON)
                    )
                    """)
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

    private String serializar(Map<String, Object> datos) {
        if (datos == null) {
            return null;
        }

        StringBuilder json = new StringBuilder("{");
        boolean primero = true;

        for (Map.Entry<String, Object> entrada : datos.entrySet()) {
            if (!primero) {
                json.append(',');
            }
            primero = false;

            json.append('"').append(escapar(entrada.getKey())).append("\":");
            Object valor = entrada.getValue();

            if (valor == null) {
                json.append("null");
            } else if (valor instanceof Number || valor instanceof Boolean) {
                json.append(valor instanceof BigDecimal decimal
                        ? decimal.toPlainString()
                        : valor);
            } else {
                json.append('"').append(escapar(valor.toString())).append('"');
            }
        }

        return json.append('}').toString();
    }


    private String escapar(String valor) {
        StringBuilder resultado = new StringBuilder();

        for (int i = 0; i < valor.length(); i++) {
            char caracter = valor.charAt(i);

            switch (caracter) {
                case '"' -> resultado.append("\\\"");
                case '\\' -> resultado.append("\\\\");
                case '\b' -> resultado.append("\\b");
                case '\f' -> resultado.append("\\f");
                case '\n' -> resultado.append("\\n");
                case '\r' -> resultado.append("\\r");
                case '\t' -> resultado.append("\\t");

                default -> {
                    if (caracter < 0x20) {
                        resultado.append(
                                String.format("\\u%04x", (int) caracter)
                        );
                    } else {
                        resultado.append(caracter);
                    }
                }
            }
        }

        return resultado.toString();
    }

}
