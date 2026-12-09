# Backend de pedidos — integración con el proyecto

Implementación sobre el ZIP fuente recibido. Conserva los módulos `dominio`, `aplicacion` e `infraestructura`, Spring Boot 4.2.0, Java 17, WebFlux, Reactor, R2DBC y MySQL 8.4.

## Endpoints

Todos requieren `Authorization: Bearer <JWT>`.

| Método | Ruta | Uso |
|---|---|---|
| POST | `/api/v1/pedidos` | Crear pedido y reservar existencias |
| GET | `/api/v1/pedidos` | Listar pedidos propios; administrador lista todos |
| GET | `/api/v1/pedidos/{id}` | Consultar pedido; propietario o administrador |
| POST | `/api/v1/pedidos/{id}/confirmacion` | Confirmar y consumir reserva del inventario |
| POST | `/api/v1/pedidos/{id}/preparacion` | Pasar pedido confirmado a preparación |
| POST | `/api/v1/pedidos/{id}/completado` | Completar pedido en preparación |
| POST | `/api/v1/pedidos/{id}/cancelacion` | Cancelar pedido pendiente o confirmado |

## Crear pedido

`POST /api/v1/pedidos`

```json
{
  "destinatario": "Cliente de prueba",
  "telefono": "3001234567",
  "direccion": "Calle 10 # 20-30",
  "complemento": "Apto 301",
  "ciudad": "Bogotá",
  "departamento": "Bogotá D.C.",
  "codigoPostal": "110111",
  "pais": "Colombia",
  "productos": [
    { "productoId": 2, "cantidad": 2 }
  ]
}
```

El cliente se toma del sujeto del JWT, no del body. El usuario debe estar activo y tener rol `CLIENTE`. Los productos deben estar activos y tener inventario suficiente.

La creación es transaccional: bloquea filas de inventario (`FOR UPDATE`), inserta cabecera y detalles, aumenta `stock_reservado`, registra movimientos `RESERVA` y auditoría. Si una operación falla, se revierte todo.

## Estados y existencias

- Al crear: `PENDIENTE`; se reserva stock (stock físico no cambia).
- Confirmar: `PENDIENTE` → `CONFIRMADA`; descuenta stock físico y reservado, y registra movimiento `SALIDA`.
- Preparar: `CONFIRMADA` → `EN_PREPARACION`.
- Completar: `EN_PREPARACION` → `COMPLETADA`.
- Cancelar pendiente: libera la reserva, registra `LIBERACION`.
- Cancelar confirmado: reingresa las unidades al stock físico y registra `ENTRADA`.

Los movimientos quedan relacionados con `id_orden` y `id_detalle_orden`.

## Descuentos

Las reglas activas se consultan en `reglas_descuento`. La ventana promocional global se define con `fecha_inicio` y `fecha_fin` de la regla `PROMOCIONAL_10`. Los límites son inclusivos y se evalúan usando la zona horaria `America/Bogota`. Si las fechas no están configuradas o el pedido se registra fuera del intervalo, no se aplica ninguno de estos descuentos.

Dentro de la ventana promocional:
- El sistema selecciona automáticamente cada pedido elegible con una probabilidad del 50 % mediante `SelectorPedidoAleatorioPort`.
- Si el pedido es seleccionado, recibe el 50 % (`ALEATORIO_50`); si no es seleccionado, recibe el 10 % (`PROMOCIONAL_10`). Son descuentos principales excluyentes.
- Si el cliente alcanza `CLIENTE_FRECUENTE_MINIMO_ORDENES` pedidos en estado `COMPLETADA` (por defecto 5), recibe un 5 % adicional sobre el saldo posterior al descuento principal.
- Cada regla aplicada se guarda en `descuentos_orden` con su base de cálculo y valor descontado.
- El descuento total se distribuye entre las líneas del pedido mediante el método de mayores residuos, de modo que la suma de `detalles_orden.descuento_linea` coincide exactamente con `ordenes.total_descuentos`, incluso con redondeos a centavos.

Configurar la ventana en MySQL (ajustar las fechas al periodo que se desea evaluar):

```sql
UPDATE reglas_descuento
SET fecha_inicio = '2026-12-01 00:00:00',
    fecha_fin = '2026-12-31 23:59:59',
    activa = TRUE
WHERE codigo = 'PROMOCIONAL_10';

UPDATE reglas_descuento
SET activa = TRUE
WHERE codigo IN ('ALEATORIO_50', 'CLIENTE_FRECUENTE_5');
```

Ajustar el umbral de cliente frecuente:

```sql
UPDATE configuraciones_sistema
SET valor = '5'
WHERE clave = 'CLIENTE_FRECUENTE_MINIMO_ORDENES';
```

La selección aleatoria se encuentra detrás de un puerto de aplicación, con implementación en infraestructura. Esto permite sustituir el generador aleatorio por una implementación controlada al realizar pruebas deterministas.

## Consultas de verificación

```sql
SELECT * FROM ordenes ORDER BY fecha_orden DESC;
SELECT * FROM detalles_orden ORDER BY id_detalle_orden DESC;
SELECT * FROM descuentos_orden ORDER BY fecha_aplicacion DESC;
SELECT * FROM movimientos_inventario WHERE id_orden IS NOT NULL ORDER BY fecha_movimiento DESC;
SELECT * FROM auditoria WHERE entidad = 'PEDIDO' ORDER BY fecha_evento DESC;
SELECT id_producto, stock_actual, stock_reservado, stock_disponible
FROM inventarios WHERE id_producto = 2;
```

## Consideraciones de alcance

- La tabla `pagos` existe en el esquema, pero este módulo no implementa pasarela ni registro de pagos. El alcance actual es ciclo de pedido y gestión de reservas.
- El listado está limitado a los 100 pedidos más recientes; aún no expone filtros ni paginación.
- La fecha promocional debe configurarse antes de esperar descuentos.
- La creación de pedidos requiere usuario con rol `CLIENTE` activo. El token de administrador debe incluir ese rol si se usa para las pruebas.

## Compilación

Desde la raíz:

```powershell
.\gradlew.bat clean :infraestructura:compileJava
```

La compilación no se pudo ejecutar en este entorno porque el wrapper intenta descargar Gradle 8.14.3 desde `services.gradle.org` y el entorno no tiene conexión DNS. Ejecuta el comando localmente y comparte el primer error si aparece para corregirlo sobre tu entorno real.
