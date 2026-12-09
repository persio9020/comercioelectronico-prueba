# Módulo de reportes CSV

Se incorporó un módulo sencillo de reportes para usuarios con rol `ADMINISTRADOR`.

## Backend

Los endpoints están protegidos por JWT y rol de administrador:

| Método | Endpoint | Contenido |
|---|---|---|
| GET | `/api/v1/reportes/productos-activos` | Productos activos, categoría, marca, precio y stock disponible |
| GET | `/api/v1/reportes/top-productos` | Top 5 de productos por unidades vendidas |
| GET | `/api/v1/reportes/top-clientes` | Top 5 de clientes por compras completadas |

Los reportes de ventas y clientes consideran únicamente órdenes cuyo estado es `COMPLETADA`.
Los CSV se generan en UTF-8 con BOM, usan punto y coma como separador y escapan los valores
entre comillas dobles para facilitar su apertura en Excel.

## Frontend

La pantalla se encuentra en `/reportes` y está disponible desde el menú lateral para administradores.
Cada tarjeta descarga directamente el archivo CSV correspondiente. Angular utiliza el interceptor
JWT existente, por lo que no se requiere enviar el token manualmente desde el componente.

## Validación

No fue posible ejecutar la compilación en este entorno porque Gradle Wrapper necesita descargar
Gradle desde `services.gradle.org` y el entorno no tiene acceso de red. Se recomienda validar
localmente con:

```bash
./gradlew :infraestructura:compileJava
```

Y para Angular:

```bash
cd frontend/comercio-electronico-web
npm ci
npm run build
```
