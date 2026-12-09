package co.com.comercioelectronico.infraestructura.persistencia.adaptador;

import co.com.comercioelectronico.aplicacion.comun.puerto.salida.TransaccionPort;
import co.com.comercioelectronico.aplicacion.pedido.modelo.CrearPedidoSolicitud;
import co.com.comercioelectronico.aplicacion.pedido.puerto.salida.PedidoRepositorioPort;
import co.com.comercioelectronico.aplicacion.pedido.puerto.salida.SelectorPedidoAleatorioPort;
import co.com.comercioelectronico.dominio.excepcion.RecursoNoEncontradoException;
import co.com.comercioelectronico.dominio.modelo.*;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Repository
public class PedidoR2dbcAdapter implements PedidoRepositorioPort {
    private static final ZoneId ZONA_HORARIA = ZoneId.of("America/Bogota");
    private static final String CLAVE_REGLA = "regla";
    private static final String CLAVE_PORCENTAJE = "porcentaje";
    private static final String CLAVE_BASE = "base";
    private static final String CLAVE_VALOR = "valor";
    private static final String CLAVE_ESTADO = "estado";
    private static final String ESTADO_PENDIENTE = "PENDIENTE";
    private static final String ESTADO_CONFIRMADA = "CONFIRMADA";
    private static final String ESTADO_EN_PREPARACION = "EN_PREPARACION";
    private static final String ESTADO_CANCELADA = "CANCELADA";
    private static final String COLUMNA_ID_PRODUCTO = "id_producto";
    private static final String COLUMNA_STOCK_ACTUAL = "stock_actual";
    private static final String COLUMNA_STOCK_RESERVADO = "stock_reservado";
    private static final String COLUMNA_ID_DETALLE_ORDEN = "id_detalle_orden";
    private static final String COLUMNA_PRECIO_VENTA = "precio_venta";
    private static final String CAMPO_SUBTOTAL = "subtotal";
    private static final String CAMPO_NUMERO = "numero";
    private static final String CAMPO_DESCUENTO = "descuento";
    private static final String CAMPO_TOTAL = "total";
    private static final String CAMPO_NOMBRE = "nombre";
    private static final String CAMPO_CANTIDAD = "cantidad";
    private static final String PARAMETRO_ORDEN = "orden";
    private static final String PARAMETRO_PRODUCTO = "producto";


    private final DatabaseClient db;
    private final TransaccionPort tx;
    private final SelectorPedidoAleatorioPort selectorPedidoAleatorio;

    public PedidoR2dbcAdapter(DatabaseClient db, TransaccionPort tx,
                              SelectorPedidoAleatorioPort selectorPedidoAleatorio) {
        this.db = db;
        this.tx = tx;
        this.selectorPedidoAleatorio = selectorPedidoAleatorio;
    }

    private record Linea(Long productoId, int cantidad, String sku, String nombre, BigDecimal precio,
                         Long detalleId, int stockAntes, int stockReservado) {
    }

    private record Descuento(Long id, String codigo, String nombre, String tipo, BigDecimal porcentaje) {
    }

    private record CuotaDescuento(Long productoId, long centavosBase, long centavosAsignados,
                                  BigDecimal residuo) {
    }

    private record DatosMovimiento(Long usuarioId, Long ordenId, Long detalleId, String tipo,
                                   int fisicoAntes, int fisicoDespues, int reservadoAntes,
                                   int reservadoDespues, String motivo) {
    }

    @Override
    public Mono<Orden> crear(Long clienteId, CrearPedidoSolicitud solicitud) {
        return tx.ejecutar(() -> validarCliente(clienteId)
                .then(Flux.fromIterable(solicitud.productos())
                        .concatMap(l -> bloquearYValidarProducto(l.productoId(), l.cantidad()))
                        .collectList())
                .flatMap(lineas -> crearConLineas(clienteId, solicitud, lineas)));
    }

    private Mono<Void> validarCliente(Long id) {
        return db.sql("""
                        SELECT u.id_usuario FROM usuarios u
                        JOIN estados_usuarios e ON e.id_estado_usuario=u.id_estado_usuario
                        JOIN usuarios_roles ur ON ur.id_usuario=u.id_usuario
                        JOIN roles r ON r.id_rol=ur.id_rol
                        WHERE u.id_usuario=:id AND u.fecha_eliminacion_logica IS NULL
                          AND e.codigo='ACTIVO' AND r.nombre='CLIENTE' AND r.activo=TRUE
                        """).bind("id", id).fetch().first()
                .switchIfEmpty(Mono.error(new IllegalArgumentException("El usuario autenticado no es un cliente activo")))
                .then();
    }

    private Mono<Linea> bloquearYValidarProducto(Long id, int cantidad) {
        return db.sql("""
                        SELECT p.id_producto,p.sku,p.nombre,p.precio_venta,
                               i.stock_actual,i.stock_reservado
                        FROM productos p
                        JOIN estados_productos ep ON ep.id_estado_producto=p.id_estado_producto
                        JOIN inventarios i ON i.id_producto=p.id_producto
                        WHERE p.id_producto=:id AND p.fecha_eliminacion_logica IS NULL
                          AND ep.codigo='ACTIVO'
                        FOR UPDATE
                        """).bind("id", id).map((r, m) -> new Linea(
                        r.get(COLUMNA_ID_PRODUCTO, Long.class), cantidad, r.get("sku", String.class),
                        r.get(CAMPO_NOMBRE, String.class), r.get(COLUMNA_PRECIO_VENTA, BigDecimal.class),
                        null, r.get(COLUMNA_STOCK_ACTUAL, Integer.class), r.get(COLUMNA_STOCK_RESERVADO, Integer.class)))
                .one()
                .switchIfEmpty(Mono.error(new RecursoNoEncontradoException("Producto activo o inventario no encontrado: " + id)))
                .flatMap(l -> {
                    if (l.stockAntes() - l.stockReservado() < cantidad)
                        return Mono.error(new IllegalArgumentException("Stock disponible insuficiente para el producto " + id));
                    return Mono.just(l);
                });
    }

    private Mono<Orden> crearConLineas(Long clienteId, CrearPedidoSolicitud s, List<Linea> lineas) {
        BigDecimal subtotal = lineas.stream().map(l -> l.precio().multiply(BigDecimal.valueOf(l.cantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
        return descuentosActivos().collectList().flatMap(reglas -> calcularDescuentos(clienteId, subtotal, reglas)
                .flatMap(aplicados -> {
                    BigDecimal descuento = aplicados.stream()
                            .map(a -> new BigDecimal(a.get(CLAVE_VALOR).toString()))
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    BigDecimal total = subtotal.subtract(descuento).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
                    String numero = "PED-" + LocalDateTime.now(ZONA_HORARIA).format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
                    return db.sql("""
                                    INSERT INTO ordenes(numero_orden,id_usuario,id_estado_orden,
                                      destinatario_entrega,telefono_entrega,direccion_entrega,complemento_entrega,
                                      ciudad_entrega,departamento_entrega,codigo_postal_entrega,pais_entrega,
                                      subtotal,total_descuentos,total,moneda)
                                    SELECT :numero,:cliente,e.id_estado_orden,:destinatario,:telefono,:direccion,
                                      :complemento,:ciudad,:departamento,:postal,:pais,:subtotal,:descuento,:total,'COP'
                                    FROM estados_ordenes e WHERE e.codigo='PENDIENTE'
                                    """)
                            .bind(CAMPO_NUMERO, numero).bind("cliente", clienteId).bind("destinatario", s.destinatario())
                            .bind("direccion", s.direccion()).bind("ciudad", s.ciudad()).bind("departamento", s.departamento())
                            .bind("pais", s.pais() == null || s.pais().isBlank() ? "Colombia" : s.pais())
                            .bind(CAMPO_SUBTOTAL, subtotal).bind(CAMPO_DESCUENTO, descuento).bind(CAMPO_TOTAL, total)
                            .bind("telefono", s.telefono() == null ? "" : s.telefono())
                            .bind("complemento", s.complemento() == null ? "" : s.complemento())
                            .bind("postal", s.codigoPostal() == null ? "" : s.codigoPostal())
                            .fetch().rowsUpdated()
                            .flatMap(n -> db.sql("SELECT id_orden FROM ordenes WHERE numero_orden=:numero")
                                    .bind(CAMPO_NUMERO, numero).map((r, m) -> r.get("id_orden", Long.class)).one())
                            .flatMap(orderId -> guardarDetallesYReservar(orderId, clienteId, lineas, aplicados)
                                    .then(guardarDescuentos(orderId, aplicados))
                                    .then(auditar(clienteId, orderId, "CREACION_PEDIDO", Map.of(), Map.of(
                                            CAMPO_NUMERO, numero, CAMPO_SUBTOTAL, subtotal, CAMPO_DESCUENTO, descuento, CAMPO_TOTAL, total)))
                                    .then(consultar(orderId, clienteId, false)));
                }));
    }

    private Flux<Descuento> descuentosActivos() {
        return db.sql("""
                SELECT id_regla_descuento,codigo,nombre,tipo,porcentaje
                FROM reglas_descuento
                WHERE activa=TRUE
                """).map((r, m) -> new Descuento(r.get("id_regla_descuento", Long.class),
                r.get("codigo", String.class), r.get(CAMPO_NOMBRE, String.class),
                r.get("tipo", String.class), r.get(CLAVE_PORCENTAJE, BigDecimal.class))).all();
    }

    private Mono<List<Map<String, Object>>> calcularDescuentos(
            Long clienteId, BigDecimal subtotal, List<Descuento> reglas) {
        LocalDateTime ahora = LocalDateTime.now(ZONA_HORARIA);
        return consultarVentanaPromocional()
                .flatMap(fechas -> ventanaPromocionalVigente(fechas, ahora)
                        ? consultarYAplicarDescuentos(clienteId, subtotal, reglas)
                        : Mono.<List<Map<String, Object>>>just(List.of()));
    }

    private Mono<LocalDateTime[]> consultarVentanaPromocional() {
        return db.sql("""
                        SELECT fecha_inicio,fecha_fin FROM reglas_descuento
                        WHERE codigo='PROMOCIONAL_10' AND activa=TRUE
                        """)
                .map((r, m) -> new LocalDateTime[]{
                        r.get("fecha_inicio", LocalDateTime.class),
                        r.get("fecha_fin", LocalDateTime.class)})
                .one()
                .defaultIfEmpty(new LocalDateTime[]{null, null});
    }

    private boolean ventanaPromocionalVigente(LocalDateTime[] fechas, LocalDateTime ahora) {
        return fechas[0] != null && fechas[1] != null
                && !ahora.isBefore(fechas[0]) && !ahora.isAfter(fechas[1]);
    }

    private Mono<List<Map<String, Object>>> consultarYAplicarDescuentos(
            Long clienteId, BigDecimal subtotal, List<Descuento> reglas) {
        Descuento promocional = buscarRegla(reglas, "PROMOCIONAL");
        Descuento aleatorio = buscarRegla(reglas, "ALEATORIO");
        Descuento frecuente = buscarRegla(reglas, "CLIENTE_FRECUENTE");

        return consultarMinimoOrdenesFrecuentes()
                .flatMap(minimo -> consultarOrdenesCompletadas(clienteId)
                        .map(completadas -> construirDescuentos(
                                subtotal, promocional, aleatorio, frecuente, completadas, minimo)));
    }

    private Descuento buscarRegla(List<Descuento> reglas, String tipo) {
        return reglas.stream().filter(regla -> tipo.equals(regla.tipo())).findFirst().orElse(null);
    }

    private Mono<Long> consultarMinimoOrdenesFrecuentes() {
        return db.sql("""
                        SELECT CAST(valor AS UNSIGNED) minimo
                        FROM configuraciones_sistema
                        WHERE clave='CLIENTE_FRECUENTE_MINIMO_ORDENES'
                        """)
                .map((r, m) -> r.get("minimo", Long.class))
                .one()
                .defaultIfEmpty(5L);
    }

    private Mono<Long> consultarOrdenesCompletadas(Long clienteId) {
        return db.sql("""
                        SELECT COUNT(*) cantidad FROM ordenes o
                        JOIN estados_ordenes e ON e.id_estado_orden=o.id_estado_orden
                        WHERE o.id_usuario=:cliente AND e.codigo='COMPLETADA'
                        """)
                .bind("cliente", clienteId)
                .map((r, m) -> r.get(CAMPO_CANTIDAD, Long.class))
                .one()
                .defaultIfEmpty(0L);
    }

    private List<Map<String, Object>> construirDescuentos(
            BigDecimal subtotal, Descuento promocional, Descuento aleatorio,
            Descuento frecuente, Long completadas, Long minimo) {
        List<Map<String, Object>> resultado = new ArrayList<>();
        boolean seleccionadoAleatoriamente = aleatorio != null
                && (promocional == null || selectorPedidoAleatorio.seleccionarPedidoConDescuentoAleatorio());
        Descuento elegido = seleccionadoAleatoriamente ? aleatorio : promocional;

        BigDecimal baseRestante = subtotal;
        if (elegido != null) {
            agregarDescuento(resultado, elegido, baseRestante);
            BigDecimal descuentoPrincipal = (BigDecimal) resultado.get(resultado.size() - 1).get(CLAVE_VALOR);
            baseRestante = baseRestante.subtract(descuentoPrincipal)
                    .max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        }
        if (completadas >= minimo && frecuente != null && baseRestante.signum() > 0) {
            agregarDescuento(resultado, frecuente, baseRestante);
        }
        return resultado;
    }

    private void agregarDescuento(List<Map<String, Object>> lista, Descuento regla, BigDecimal base) {
        BigDecimal porcentaje = regla.porcentaje().min(new BigDecimal("100"));
        BigDecimal valor = base.multiply(porcentaje).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put(CLAVE_REGLA, regla);
        m.put(CLAVE_PORCENTAJE, porcentaje);
        m.put(CLAVE_BASE, base);
        m.put(CLAVE_VALOR, valor);
        lista.add(m);
    }

    private Mono<Void> guardarDetallesYReservar(Long orderId, Long clienteId, List<Linea> lineas, List<Map<String, Object>> descuentos) {
        BigDecimal subtotalPedido = lineas.stream()
                .map(l -> l.precio().multiply(BigDecimal.valueOf(l.cantidad())).setScale(2, RoundingMode.HALF_UP))
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
        BigDecimal descuentoPedido = descuentos.stream()
                .map(d -> (BigDecimal) d.get(CLAVE_VALOR))
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
        Map<Long, BigDecimal> descuentosPorProducto = distribuirDescuentoPorLinea(
                lineas, subtotalPedido, descuentoPedido);

        return Flux.fromIterable(lineas).concatMap(l -> {
            BigDecimal sub = l.precio().multiply(BigDecimal.valueOf(l.cantidad())).setScale(2, RoundingMode.HALF_UP);
            BigDecimal desc = descuentosPorProducto.getOrDefault(l.productoId(), BigDecimal.ZERO.setScale(2));
            BigDecimal total = sub.subtract(desc).setScale(2, RoundingMode.HALF_UP);
            return db.sql("""
                            INSERT INTO detalles_orden(id_orden,id_producto,nombre_producto_snapshot,sku_snapshot,
                              cantidad,precio_unitario,subtotal_linea,descuento_linea,total_linea)
                            VALUES(:orden,:producto,:nombre,:sku,:cantidad,:precio,:subtotal,:descuento,:total)
                            """).bind(PARAMETRO_ORDEN, orderId).bind(PARAMETRO_PRODUCTO, l.productoId()).bind(CAMPO_NOMBRE, l.nombre())
                    .bind("sku", l.sku()).bind(CAMPO_CANTIDAD, l.cantidad()).bind("precio", l.precio())
                    .bind(CAMPO_SUBTOTAL, sub).bind(CAMPO_DESCUENTO, desc).bind(CAMPO_TOTAL, total)
                    .fetch().rowsUpdated()
                    .then(db.sql("SELECT id_detalle_orden FROM detalles_orden WHERE id_orden=:orden AND id_producto=:producto")
                            .bind(PARAMETRO_ORDEN, orderId).bind(PARAMETRO_PRODUCTO, l.productoId()).map((r, m) -> r.get(COLUMNA_ID_DETALLE_ORDEN, Long.class)).one())
                    .flatMap(detalleId -> db.sql("""
                                    UPDATE inventarios SET stock_reservado=stock_reservado+:cantidad
                                    WHERE id_producto=:producto AND stock_actual-stock_reservado>=:cantidad
                                    """).bind(CAMPO_CANTIDAD, l.cantidad()).bind(PARAMETRO_PRODUCTO, l.productoId()).fetch().rowsUpdated()
                            .flatMap(n -> n == 1 ? Mono.empty() : Mono.error(new IllegalArgumentException("Stock insuficiente concurrente")))
                            .then(insertarMovimiento(l, new DatosMovimiento(clienteId, orderId, detalleId, "RESERVA",
                                    l.stockAntes(), l.stockAntes(), l.stockReservado(),
                                    l.stockReservado() + l.cantidad(), "Reserva por pedido " + orderId))));
        }).then();
    }


    /**
     * Distribuye el descuento total de la orden entre sus líneas usando el método
     * de mayores residuos. Así, la suma de descuento_linea coincide exactamente
     * con ordenes.total_descuentos, incluso cuando hay redondeos a centavos.
     */
    private Map<Long, BigDecimal> distribuirDescuentoPorLinea(
            List<Linea> lineas, BigDecimal subtotalPedido, BigDecimal descuentoPedido) {
        Map<Long, BigDecimal> resultado = inicializarDescuentosPorProducto(lineas);
        long subtotalCentavos = subtotalPedido.movePointRight(2).longValueExact();
        long descuentoCentavos = descuentoPedido.movePointRight(2).longValueExact();

        if (subtotalCentavos <= 0 || descuentoCentavos <= 0) {
            return resultado;
        }
        validarDescuentoNoSuperiorAlSubtotal(descuentoCentavos, subtotalCentavos);

        List<CuotaDescuento> cuotas = calcularCuotasDescuento(
                lineas, subtotalCentavos, descuentoCentavos);
        asignarCentavosRestantes(cuotas, descuentoCentavos, resultado);
        return resultado;
    }

    private Map<Long, BigDecimal> inicializarDescuentosPorProducto(List<Linea> lineas) {
        Map<Long, BigDecimal> resultado = new LinkedHashMap<>();
        for (Linea linea : lineas) {
            resultado.put(linea.productoId(), BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        }
        return resultado;
    }

    private void validarDescuentoNoSuperiorAlSubtotal(long descuentoCentavos, long subtotalCentavos) {
        if (descuentoCentavos > subtotalCentavos) {
            throw new IllegalArgumentException("El descuento de la orden no puede superar el subtotal");
        }
    }

    private List<CuotaDescuento> calcularCuotasDescuento(
            List<Linea> lineas, long subtotalCentavos, long descuentoCentavos) {
        List<CuotaDescuento> cuotas = new ArrayList<>();
        for (Linea linea : lineas) {
            BigDecimal subtotalLinea = linea.precio().multiply(BigDecimal.valueOf(linea.cantidad()))
                    .setScale(2, RoundingMode.HALF_UP);
            long baseCentavos = subtotalLinea.movePointRight(2).longValueExact();
            BigDecimal cuotaExacta = BigDecimal.valueOf(descuentoCentavos)
                    .multiply(BigDecimal.valueOf(baseCentavos))
                    .divide(BigDecimal.valueOf(subtotalCentavos), 12, RoundingMode.DOWN);
            long cuotaEntera = cuotaExacta.setScale(0, RoundingMode.DOWN).longValueExact();
            BigDecimal residuo = cuotaExacta.subtract(BigDecimal.valueOf(cuotaEntera));
            cuotas.add(new CuotaDescuento(linea.productoId(), baseCentavos, cuotaEntera, residuo));
        }
        return cuotas;
    }

    private void asignarCentavosRestantes(
            List<CuotaDescuento> cuotas, long descuentoCentavos,
            Map<Long, BigDecimal> resultado) {
        long centavosAsignados = cuotas.stream()
                .mapToLong(CuotaDescuento::centavosAsignados)
                .sum();
        long centavosPendientes = descuentoCentavos - centavosAsignados;

        Map<Long, Long> asignacionFinal = new HashMap<>();
        cuotas.forEach(cuota -> asignacionFinal.put(
                cuota.productoId(), cuota.centavosAsignados()));
        List<CuotaDescuento> ordenadas = cuotas.stream()
                .sorted(Comparator.comparing(CuotaDescuento::residuo).reversed())
                .toList();

        for (int i = 0; i < centavosPendientes; i++) {
            CuotaDescuento cuota = ordenadas.get(i);
            asignacionFinal.compute(cuota.productoId(), (id, actual) -> actual + 1);
        }
        asignacionFinal.forEach((productoId, centavos) ->
                resultado.put(productoId, BigDecimal.valueOf(centavos)
                        .movePointLeft(2).setScale(2, RoundingMode.HALF_UP)));
    }

    private Mono<Void> insertarMovimiento(Linea linea, DatosMovimiento datos) {
        int cantidad = switch (datos.tipo()) {
            case "ENTRADA", "SALIDA", "AJUSTE_POSITIVO", "AJUSTE_NEGATIVO" ->
                    Math.abs(datos.fisicoDespues() - datos.fisicoAntes());
            case "RESERVA", "LIBERACION" ->
                    Math.abs(datos.reservadoDespues() - datos.reservadoAntes());
            default -> throw new IllegalArgumentException(
                    "Tipo de movimiento no soportado: " + datos.tipo());
        };

        if (cantidad <= 0) {
            return Mono.error(new IllegalArgumentException(
                    "La cantidad del movimiento debe ser mayor que cero"));
        }

        return db.sql("""
                        INSERT INTO movimientos_inventario(
                            id_producto, id_usuario, id_orden, id_detalle_orden, tipo_movimiento,
                            cantidad, stock_fisico_anterior, stock_fisico_posterior,
                            stock_reservado_anterior, stock_reservado_posterior, motivo
                        )
                        VALUES(:producto, :usuario, :orden, :detalle, :tipo, :cantidad,
                               :fa, :fd, :ra, :rd, :motivo)
                        """)
                .bind(PARAMETRO_PRODUCTO, linea.productoId())
                .bind("usuario", datos.usuarioId())
                .bind(PARAMETRO_ORDEN, datos.ordenId())
                .bind("detalle", datos.detalleId())
                .bind("tipo", datos.tipo())
                .bind(CAMPO_CANTIDAD, cantidad)
                .bind("fa", datos.fisicoAntes())
                .bind("fd", datos.fisicoDespues())
                .bind("ra", datos.reservadoAntes())
                .bind("rd", datos.reservadoDespues())
                .bind("motivo", datos.motivo())
                .fetch()
                .rowsUpdated()
                .then();
    }

    private Mono<Void> guardarDescuentos(Long order, List<Map<String, Object>> descuentos) {
        return Flux.fromIterable(descuentos).concatMap(d -> {
            Descuento r = (Descuento) d.get(CLAVE_REGLA);
            return db.sql("""
                            INSERT INTO descuentos_orden(id_orden,id_regla_descuento,codigo_regla_snapshot,
                             nombre_regla_snapshot,tipo_descuento_snapshot,porcentaje_aplicado,base_calculo,valor_descontado)
                            VALUES(:orden,:regla,:codigo,:nombre,:tipo,:porcentaje,:base,:valor)
                            """).bind(PARAMETRO_ORDEN, order).bind(CLAVE_REGLA, r.id()).bind("codigo", r.codigo()).bind(CAMPO_NOMBRE, r.nombre())
                    .bind("tipo", r.tipo()).bind(CLAVE_PORCENTAJE, d.get(CLAVE_PORCENTAJE)).bind("base", d.get(CLAVE_BASE))
                    .bind(CLAVE_VALOR, d.get(CLAVE_VALOR)).fetch().rowsUpdated();
        }).then();
    }

    @Override
    public Mono<Orden> consultar(Long id, Long solicitante, boolean admin) {
        String filtro = admin ? "" : " AND o.id_usuario=:solicitante";
        DatabaseClient.GenericExecuteSpec q = db.sql("""
                SELECT o.id_orden,o.numero_orden,o.id_usuario,o.id_estado_orden,e.codigo estado,
                 o.destinatario_entrega,o.telefono_entrega,o.direccion_entrega,o.ciudad_entrega,
                 o.departamento_entrega,o.subtotal,o.total_descuentos,o.total,o.fecha_orden,o.fecha_actualizacion
                FROM ordenes o JOIN estados_ordenes e ON e.id_estado_orden=o.id_estado_orden
                WHERE o.id_orden=:id
                """ + filtro).bind("id", id);
        if (!admin) q = q.bind("solicitante", solicitante);
        return q.map((r, m) -> mapOrden(r)).one()
                .switchIfEmpty(Mono.error(new RecursoNoEncontradoException("Pedido no encontrado")))
                .flatMap(o -> cargarDetalles(o));
    }

    @Override
    public Flux<Orden> listar(Long solicitante, boolean admin) {
        String filtro = admin ? "" : " WHERE o.id_usuario=:solicitante";
        DatabaseClient.GenericExecuteSpec q = db.sql("""
                SELECT o.id_orden,o.numero_orden,o.id_usuario,o.id_estado_orden,e.codigo estado,
                 o.destinatario_entrega,o.telefono_entrega,o.direccion_entrega,o.ciudad_entrega,
                 o.departamento_entrega,o.subtotal,o.total_descuentos,o.total,o.fecha_orden,o.fecha_actualizacion
                FROM ordenes o JOIN estados_ordenes e ON e.id_estado_orden=o.id_estado_orden
                """ + filtro + " ORDER BY o.fecha_orden DESC LIMIT 100");
        if (!admin) q = q.bind("solicitante", solicitante);
        return q.map((r, m) -> mapOrden(r)).all().concatMap(this::cargarDetalles);
    }

    private Orden mapOrden(io.r2dbc.spi.Row r) {
        Usuario u = Usuario.builder().id(r.get("id_usuario", Long.class)).build();
        EstadoOrden e = EstadoOrden.builder().id(r.get("id_estado_orden", Long.class)).codigo(r.get(CLAVE_ESTADO, String.class)).build();
        return Orden.builder().id(r.get("id_orden", Long.class)).numero(r.get("numero_orden", String.class))
                .cliente(u).estado(e).nombreDestinatario(r.get("destinatario_entrega", String.class))
                .telefonoEntrega(r.get("telefono_entrega", String.class)).direccionEntrega(r.get("direccion_entrega", String.class))
                .ciudadEntrega(r.get("ciudad_entrega", String.class)).departamentoEntrega(r.get("departamento_entrega", String.class))
                .subtotal(r.get(CAMPO_SUBTOTAL, BigDecimal.class)).descuentoTotal(r.get("total_descuentos", BigDecimal.class))
                .total(r.get(CAMPO_TOTAL, BigDecimal.class)).fechaCreacion(r.get("fecha_orden", LocalDateTime.class))
                .fechaActualizacion(r.get("fecha_actualizacion", LocalDateTime.class)).build();
    }

    private Mono<Orden> cargarDetalles(Orden o) {
        return db.sql("""
                        SELECT id_detalle_orden,id_producto,sku_snapshot,nombre_producto_snapshot,cantidad,
                         precio_unitario,descuento_linea,total_linea
                        FROM detalles_orden WHERE id_orden=:id ORDER BY id_detalle_orden
                        """).bind("id", o.getId()).map((r, m) -> DetalleOrden.builder().id(r.get(COLUMNA_ID_DETALLE_ORDEN, Long.class))
                        .producto(Producto.builder().id(r.get(COLUMNA_ID_PRODUCTO, Long.class)).build())
                        .skuProducto(r.get("sku_snapshot", String.class)).nombreProducto(r.get("nombre_producto_snapshot", String.class))
                        .cantidad(r.get(CAMPO_CANTIDAD, Integer.class)).precioUnitario(r.get("precio_unitario", BigDecimal.class))
                        .subtotal(r.get("precio_unitario", BigDecimal.class).multiply(BigDecimal.valueOf(r.get(CAMPO_CANTIDAD, Integer.class))))
                        .porcentajeDescuento(BigDecimal.ZERO).total(r.get("total_linea", BigDecimal.class)).build()).all()
                .collectList().map(detalles -> {
                    o.setDetalles(detalles);
                    return o;
                });
    }

    @Override
    public Mono<Orden> confirmar(Long id, Long actor, boolean admin) {
        return tx.ejecutar(() -> obtenerEstado(id, actor, admin).flatMap(o -> {
            if (!ESTADO_PENDIENTE.equals(o.getEstado().getCodigo()))
                return Mono.error(new IllegalArgumentException("Solo se pueden confirmar pedidos pendientes"));
            return consumirReservas(id, actor)
                    .then(actualizarEstado(id, ESTADO_CONFIRMADA, "fecha_confirmacion"))
                    .then(auditar(actor, id, "CONFIRMACION_PEDIDO", Map.of(CLAVE_ESTADO, ESTADO_PENDIENTE), Map.of(CLAVE_ESTADO, ESTADO_CONFIRMADA)))
                    .then(consultar(id, actor, admin));
        }));
    }

    @Override
    public Mono<Orden> cancelar(Long id, Long actor, boolean admin) {
        return tx.ejecutar(() -> obtenerEstado(id, actor, admin)
                .flatMap(o -> {
                    String actual = o.getEstado().getCodigo();
                    if (!Set.of(ESTADO_PENDIENTE, ESTADO_CONFIRMADA).contains(actual))
                        return Mono.error(new IllegalArgumentException("Solo se pueden cancelar pedidos pendientes o confirmados"));
                    Mono<Void> reversar = ESTADO_PENDIENTE.equals(actual)
                            ? liberarReservas(id, actor)
                            : reingresarStockConfirmado(id, actor);
                    return reversar.then(actualizarEstado(id, ESTADO_CANCELADA, "fecha_cancelacion"))
                            .then(auditar(actor, id, "CANCELACION_PEDIDO", Map.of(CLAVE_ESTADO, actual), Map.of(CLAVE_ESTADO, ESTADO_CANCELADA)))
                            .then(consultar(id, actor, admin));
                }));
    }

    @Override
    public Mono<Orden> completar(Long id, Long actor, boolean admin) {
        return tx.ejecutar(() -> obtenerEstado(id, actor, admin).flatMap(o -> {
            if (!ESTADO_EN_PREPARACION.equals(o.getEstado().getCodigo()))
                return Mono.error(new IllegalArgumentException("El pedido debe estar EN_PREPARACION para completarse"));
            return actualizarEstado(id, "COMPLETADA", "fecha_completada")
                    .then(auditar(actor, id, "COMPLETAR_PEDIDO", Map.of(CLAVE_ESTADO, ESTADO_EN_PREPARACION), Map.of(CLAVE_ESTADO, "COMPLETADA")))
                    .then(consultar(id, actor, admin));
        }));
    }

    @Override
    public Mono<Orden> preparar(Long id, Long actor, boolean admin) {
        return cambiarEstado(id, actor, admin, ESTADO_CONFIRMADA, ESTADO_EN_PREPARACION, "PREPARAR_PEDIDO");
    }

    private Mono<Orden> cambiarEstado(Long id, Long actor, boolean admin, String esperado, String nuevo, String accion) {
        return tx.ejecutar(() -> obtenerEstado(id, actor, admin).flatMap(o -> {
            if (!esperado.equals(o.getEstado().getCodigo()))
                return Mono.error(new IllegalArgumentException("El pedido debe estar en estado " + esperado));
            return actualizarEstado(id, nuevo, null)
                    .then(auditar(actor, id, accion, Map.of(CLAVE_ESTADO, esperado), Map.of(CLAVE_ESTADO, nuevo)))
                    .then(consultar(id, actor, admin));
        }));
    }

    private Mono<Orden> obtenerEstado(Long id, Long actor, boolean admin) {
        return consultar(id, actor, admin);
    }

    private Mono<Void> actualizarEstado(Long id, String estado, String fecha) {
        String columna = fecha == null ? "fecha_actualizacion" : fecha;
        String sql = "UPDATE ordenes o JOIN estados_ordenes e ON e.codigo=:estado SET o.id_estado_orden=e.id_estado_orden" +
                (fecha == null ? "" : ",o." + columna + "=CURRENT_TIMESTAMP(6)") + " WHERE o.id_orden=:id";
        return db.sql(sql).bind(CLAVE_ESTADO, estado).bind("id", id).fetch().rowsUpdated().then();
    }

    private Mono<Void> reingresarStockConfirmado(Long order, Long actor) {
        return db.sql("""
                        SELECT d.id_producto,d.id_detalle_orden,d.cantidad,i.stock_actual,i.stock_reservado,
                               p.sku,p.nombre,p.precio_venta
                        FROM detalles_orden d JOIN inventarios i ON i.id_producto=d.id_producto
                        JOIN productos p ON p.id_producto=d.id_producto
                        WHERE d.id_orden=:orden FOR UPDATE
                        """).bind(PARAMETRO_ORDEN, order)
                .map((r, m) -> new Linea(r.get(COLUMNA_ID_PRODUCTO, Long.class), r.get(CAMPO_CANTIDAD, Integer.class),
                        r.get("sku", String.class), r.get(CAMPO_NOMBRE, String.class), r.get(COLUMNA_PRECIO_VENTA, BigDecimal.class),
                        r.get(COLUMNA_ID_DETALLE_ORDEN, Long.class), r.get(COLUMNA_STOCK_ACTUAL, Integer.class),
                        r.get(COLUMNA_STOCK_RESERVADO, Integer.class))).all()
                .concatMap(l -> db.sql("""
                                UPDATE inventarios SET stock_actual=stock_actual+:cantidad
                                WHERE id_producto=:producto
                                """).bind(CAMPO_CANTIDAD, l.cantidad()).bind(PARAMETRO_PRODUCTO, l.productoId()).fetch().rowsUpdated()
                        .then(insertarMovimiento(l, new DatosMovimiento(actor, order, l.detalleId(), "ENTRADA",
                                l.stockAntes(), l.stockAntes() + l.cantidad(), l.stockReservado(),
                                l.stockReservado(), "Reingreso por cancelación de pedido confirmado " + order))))
                .then();
    }

    private Mono<Void> consumirReservas(Long order, Long actor) {
        return db.sql("""
                        SELECT d.id_producto,d.id_detalle_orden,d.cantidad,i.stock_actual,i.stock_reservado,
                               p.sku,p.nombre,p.precio_venta
                        FROM detalles_orden d
                        JOIN inventarios i ON i.id_producto=d.id_producto
                        JOIN productos p ON p.id_producto=d.id_producto
                        WHERE d.id_orden=:orden
                        FOR UPDATE
                        """).bind(PARAMETRO_ORDEN, order)
                .map((r, m) -> new Linea(r.get(COLUMNA_ID_PRODUCTO, Long.class), r.get(CAMPO_CANTIDAD, Integer.class),
                        r.get("sku", String.class), r.get(CAMPO_NOMBRE, String.class), r.get(COLUMNA_PRECIO_VENTA, BigDecimal.class),
                        r.get(COLUMNA_ID_DETALLE_ORDEN, Long.class), r.get(COLUMNA_STOCK_ACTUAL, Integer.class),
                        r.get(COLUMNA_STOCK_RESERVADO, Integer.class))).all()
                .concatMap(l -> {
                    if (l.stockReservado() < l.cantidad() || l.stockAntes() < l.cantidad())
                        return Mono.error(new IllegalStateException("La reserva del pedido no es consistente"));
                    return db.sql("""
                                    UPDATE inventarios
                                    SET stock_actual=stock_actual-:cantidad,
                                        stock_reservado=stock_reservado-:cantidad
                                    WHERE id_producto=:producto
                                    """).bind(CAMPO_CANTIDAD, l.cantidad()).bind(PARAMETRO_PRODUCTO, l.productoId()).fetch().rowsUpdated()
                            .then(insertarMovimiento(l, new DatosMovimiento(actor, order, l.detalleId(), "SALIDA",
                                    l.stockAntes(), l.stockAntes() - l.cantidad(),
                                    l.stockReservado(), l.stockReservado() - l.cantidad(),
                                    "Consumo de reserva por confirmación de pedido " + order)));
                }).then();
    }

    private Mono<Void> liberarReservas(Long order, Long actor) {
        return db.sql("""
                        SELECT d.id_producto,d.id_detalle_orden,d.cantidad,i.stock_actual,i.stock_reservado
                        FROM detalles_orden d JOIN inventarios i ON i.id_producto=d.id_producto
                        WHERE d.id_orden=:orden FOR UPDATE
                        """).bind(PARAMETRO_ORDEN, order).map((r, m) -> new Object[]{r.get(COLUMNA_ID_PRODUCTO, Long.class),
                        r.get(COLUMNA_ID_DETALLE_ORDEN, Long.class), r.get(CAMPO_CANTIDAD, Integer.class),
                        r.get(COLUMNA_STOCK_ACTUAL, Integer.class), r.get(COLUMNA_STOCK_RESERVADO, Integer.class)}).all()
                .concatMap(v -> {
                    Long p = (Long) v[0], d = (Long) v[1];
                    int c = (Integer) v[2], fis = (Integer) v[3], res = (Integer) v[4];
                    if (res < c)
                        return Mono.error(new IllegalStateException("La reserva del pedido no es consistente"));
                    return db.sql("UPDATE inventarios SET stock_reservado=stock_reservado-:c WHERE id_producto=:p")
                            .bind("c", c).bind("p", p).fetch().rowsUpdated()
                            .then(insertarMovimiento(new Linea(p, c, "", "", BigDecimal.ZERO, null, fis, res),
                            new DatosMovimiento(actor, order, d, "LIBERACION", fis, fis, res, res - c,
                                    "Liberación por cancelación de pedido " + order)));
                }).then();
    }

    private Mono<Void> auditar(Long actor, Long id, String accion, Map<String, Object> antes, Map<String, Object> despues) {
        return db.sql("""
                        INSERT INTO auditoria(id_usuario,accion,entidad,identificador_registro,datos_anteriores,datos_nuevos)
                        VALUES(:actor,:accion,'PEDIDO',:id,CAST(:antes AS JSON),CAST(:despues AS JSON))
                        """).bind("actor", actor).bind("accion", accion).bind("id", id.toString())
                .bind("antes", json(antes)).bind("despues", json(despues)).fetch().rowsUpdated().then();
    }

    private String json(Map<String, Object> m) {
        StringBuilder b = new StringBuilder("{");
        int i = 0;
        for (var e : m.entrySet()) {
            if (i++ > 0) b.append(",");
            b.append('"').append(e.getKey()).append('"').append(":");
            Object v = e.getValue();
            b.append(v instanceof Number ? v.toString() : "\"" + String.valueOf(v).replace("\"", "\\\"") + "\"");
        }
        return b.append("}").toString();
    }
}
