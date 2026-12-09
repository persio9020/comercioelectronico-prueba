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

Se consultan las reglas activas en `reglas_descuento`. La ventana promocional se define con `fecha_inicio` y `fecha_fin` de la regla `PROMOCIONAL_10`. Si no están configuradas o el pedido está fuera del intervalo, no se aplica ningún descuento.

Dentro de la ventana:
- Se selecciona al azar entre la regla promocional del 10 % y la regla aleatoria del 50 % (esta última reemplaza a la promocional).
- Si el cliente tiene al menos `CLIENTE_FRECUENTE_MINIMO_ORDENES` pedidos completados (por defecto 5), se suma el 5 % adicional.
- El porcentaje combinado se limita al 100 %.
- Cada descuento se guarda en `descuentos_orden` con datos snapshot.

Configurar la ventana en MySQL (ajustar fechas al periodo de la prueba):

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

La selección aleatoria es una probabilidad 50/50 por pedido, ejecutada en la capa de aplicación de persistencia. Para una evaluación formal de aleatoriedad reproducible conviene extraerla a un puerto de dominio con generador inyectable.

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
