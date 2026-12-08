# Backend de inventario

Este paquete conserva el proyecto completo y añade la integración de inventario sobre la arquitectura hexagonal existente.

## Endpoints

Todos los endpoints están bajo `/api/v1/productos/{productoId}/inventario`.

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/{productoId}/inventario` | Consultar existencias actuales, reservadas y disponibles |
| POST | `/{productoId}/inventario/ajustes` | Registrar una entrada, salida o ajuste manual |
| GET | `/{productoId}/inventario/movimientos` | Consultar el historial de movimientos |

Se requiere JWT para realizar ajustes. El usuario autenticado se utiliza como responsable del movimiento.

## Ejemplo: consultar inventario

```http
GET /api/v1/productos/1/inventario
Authorization: Bearer <JWT>
```

Respuesta de ejemplo:

```json
{
  "productoId": 1,
  "stockActual": 0,
  "stockReservado": 0,
  "stockDisponible": 0,
  "fechaActualizacion": "2026-12-08T21:13:21"
}
```

## Ejemplo: registrar entrada

```http
POST /api/v1/productos/1/inventario/ajustes
Authorization: Bearer <JWT>
Content-Type: application/json
```

```json
{
  "tipoMovimiento": "ENTRADA",
  "cantidad": 25,
  "motivo": "Recepción inicial de mercancía"
}
```

Respuesta esperada: `201 Created`. El inventario pasa a stock actual 25, reservado 0 y disponible 25.

## Tipos de ajuste manual admitidos

- `ENTRADA`: incrementa stock físico.
- `AJUSTE_POSITIVO`: incrementa stock físico por corrección.
- `SALIDA`: disminuye stock físico.
- `AJUSTE_NEGATIVO`: disminuye stock físico por corrección.

`RESERVA` y `LIBERACION` no se permiten en este endpoint manual. Se reservan para el flujo de pedidos, para no alterar las reservas sin una orden asociada.

La cantidad debe ser positiva. Una salida no puede dejar el stock físico por debajo del stock reservado. Los ajustes sobre productos inactivos son rechazados.

## Concurrencia y transacción

Cada ajuste se ejecuta dentro de `TransactionalOperator`. El adaptador obtiene el inventario con `SELECT ... FOR UPDATE` y el caso de uso realiza las lecturas en secuencia para mantener el bloqueo dentro de la transacción.

La actualización de `inventarios`, la inserción en `movimientos_inventario` y la inserción de auditoría (`auditoria`, entidad `INVENTARIO`) pertenecen a la misma transacción. Si cualquiera falla, se revierte el conjunto.

## Consultar historial de movimientos

```http
GET /api/v1/productos/1/inventario/movimientos
Authorization: Bearer <JWT>
```

Devuelve los movimientos del producto, del más reciente al más antiguo, incluyendo stock físico y reservado antes y después.

## Consultas SQL de verificación

Inventario:

```sql
SELECT p.id_producto, p.sku, p.nombre,
       i.stock_actual, i.stock_reservado, i.stock_disponible
FROM productos p
JOIN inventarios i ON i.id_producto = p.id_producto
WHERE p.id_producto = 1;
```

Movimientos:

```sql
SELECT id_movimiento_inventario, id_producto, id_usuario,
       tipo_movimiento, cantidad,
       stock_fisico_anterior, stock_fisico_posterior,
       stock_reservado_anterior, stock_reservado_posterior,
       motivo, fecha_movimiento
FROM movimientos_inventario
WHERE id_producto = 1
ORDER BY fecha_movimiento DESC;
```

Auditoría:

```sql
SELECT id_auditoria, id_usuario, accion, entidad,
       identificador_registro, datos_anteriores, datos_nuevos, fecha_evento
FROM auditoria
WHERE entidad = 'INVENTARIO'
  AND identificador_registro = '1'
ORDER BY fecha_evento DESC;
```

## Compilación

Desde la raíz del proyecto:

```powershell
.\gradlew.bat clean :infraestructura:compileJava
```

Luego inicia la aplicación y prueba los endpoints con Postman. La compilación debe confirmarse en el entorno local con la misma versión de Gradle y JDK configuradas en el proyecto.
