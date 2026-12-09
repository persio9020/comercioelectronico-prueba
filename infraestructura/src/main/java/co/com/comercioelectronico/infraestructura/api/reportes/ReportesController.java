package co.com.comercioelectronico.infraestructura.api.reportes;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reportes")
public class ReportesController {

    private static final String UTF8_BOM = "\uFEFF";
    private final DatabaseClient db;

    public ReportesController(DatabaseClient db) {
        this.db = db;
    }

    @GetMapping(value = "/productos-activos", produces = "text/csv")
    public Mono<ResponseEntity<byte[]>> productosActivos() {
        return db.sql("""
                SELECT p.id_producto, p.sku, p.nombre, p.precio_venta,
                       c.nombre AS categoria, m.nombre AS marca,
                       COALESCE(i.stock_disponible, 0) AS stock_disponible
                FROM productos p
                JOIN estados_productos ep ON ep.id_estado_producto = p.id_estado_producto
                LEFT JOIN categorias c ON c.id_categoria = p.id_categoria
                LEFT JOIN marcas m ON m.id_marca = p.id_marca
                LEFT JOIN inventarios i ON i.id_producto = p.id_producto
                WHERE ep.codigo = 'ACTIVO' AND p.fecha_eliminacion_logica IS NULL
                ORDER BY p.nombre
                """)
                .map((row, metadata) -> List.of(
                        value(row.get("id_producto")), value(row.get("sku")),
                        value(row.get("nombre")), value(row.get("precio_venta")),
                        value(row.get("categoria")), value(row.get("marca")),
                        value(row.get("stock_disponible"))))
                .all()
                .collectList()
                .map(rows -> csvResponse("productos-activos", List.of(
                        "ID", "SKU", "Producto", "Precio venta", "Categoría", "Marca", "Stock disponible"), rows));
    }

    @GetMapping(value = "/top-productos", produces = "text/csv")
    public Mono<ResponseEntity<byte[]>> topProductos() {
        return db.sql("""
                SELECT d.id_producto, d.sku_snapshot AS sku,
                       d.nombre_producto_snapshot AS producto,
                       SUM(d.cantidad) AS unidades_vendidas,
                       SUM(d.total_linea) AS total_vendido
                FROM detalles_orden d
                JOIN ordenes o ON o.id_orden = d.id_orden
                JOIN estados_ordenes eo ON eo.id_estado_orden = o.id_estado_orden
                WHERE eo.codigo = 'COMPLETADA'
                GROUP BY d.id_producto, d.sku_snapshot, d.nombre_producto_snapshot
                ORDER BY unidades_vendidas DESC, total_vendido DESC
                LIMIT 5
                """)
                .map((row, metadata) -> List.of(
                        value(row.get("id_producto")), value(row.get("sku")),
                        value(row.get("producto")), value(row.get("unidades_vendidas")),
                        value(row.get("total_vendido"))))
                .all()
                .collectList()
                .map(rows -> csvResponse("top-5-productos", List.of(
                        "ID producto", "SKU", "Producto", "Unidades vendidas", "Total vendido COP"), rows));
    }

    @GetMapping(value = "/top-clientes", produces = "text/csv")
    public Mono<ResponseEntity<byte[]>> topClientes() {
        return db.sql("""
                SELECT u.id_usuario,
                       CONCAT(u.nombres, ' ', u.apellidos) AS cliente,
                       u.correo_electronico AS correo,
                       COUNT(o.id_orden) AS compras_realizadas,
                       SUM(o.total) AS total_comprado
                FROM ordenes o
                JOIN usuarios u ON u.id_usuario = o.id_usuario
                JOIN estados_ordenes eo ON eo.id_estado_orden = o.id_estado_orden
                WHERE eo.codigo = 'COMPLETADA'
                GROUP BY u.id_usuario, u.nombres, u.apellidos, u.correo_electronico
                ORDER BY compras_realizadas DESC, total_comprado DESC
                LIMIT 5
                """)
                .map((row, metadata) -> List.of(
                        value(row.get("id_usuario")), value(row.get("cliente")),
                        value(row.get("correo")), value(row.get("compras_realizadas")),
                        value(row.get("total_comprado"))))
                .all()
                .collectList()
                .map(rows -> csvResponse("top-5-clientes-frecuentes", List.of(
                        "ID cliente", "Cliente", "Correo", "Compras realizadas", "Total comprado COP"), rows));
    }

    private ResponseEntity<byte[]> csvResponse(String nombre, List<String> encabezados,
                                                List<List<String>> filas) {
        StringBuilder csv = new StringBuilder(UTF8_BOM);
        csv.append(encabezados.stream().map(this::celda).reduce((a, b) -> a + ";" + b).orElse(""))
                .append("\r\n");
        filas.forEach(fila -> csv.append(fila.stream().map(this::celda)
                .reduce((a, b) -> a + ";" + b).orElse("")).append("\r\n"));

        String fecha = LocalDate.now(ZoneId.of("America/Bogota"))
                .format(DateTimeFormatter.BASIC_ISO_DATE);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + nombre + "-" + fecha + ".csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    private String celda(String valor) {
        String seguro = valor == null ? "" : valor;
        return "\"" + seguro.replace("\"", "\"\"") + "\"";
    }

    private String value(Object value) {
        return value == null ? "" : value.toString();
    }
}
