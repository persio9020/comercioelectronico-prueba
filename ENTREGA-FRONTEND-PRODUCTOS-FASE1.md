# Entrega frontend - Módulo de productos (fase 1)

Esta entrega incorpora el listado de productos conectado a los endpoints existentes del backend.

## Incluye

- Consulta paginada de `GET /api/v1/productos`.
- Búsqueda por nombre, SKU y descripción mediante el parámetro `texto`.
- Filtros por categoría, marca, precio mínimo y precio máximo.
- Ordenamiento por nombre, SKU, precio o fecha, ascendente/descendente.
- Consulta de catálogos desde `GET /api/v1/categorias` y `GET /api/v1/marcas`.
- Panel lateral de detalle usando los datos devueltos por el listado.
- Estados de carga, error y resultado vacío.
- Se conserva el interceptor JWT existente y el diseño de ComercioPro.

## Archivos

- `frontend/comercio-electronico-web/src/app/core/models/producto.model.ts` (nuevo)
- `frontend/comercio-electronico-web/src/app/core/services/producto.service.ts` (nuevo)
- `frontend/comercio-electronico-web/src/app/features/productos/productos.component.ts` (nuevo)
- `frontend/comercio-electronico-web/src/app/app.routes.ts` (actualizado)
- `frontend/comercio-electronico-web/src/styles.css` (actualizado)

## Aplicación

Extrae el ZIP en la raíz del repositorio `comercioelectronico-prueba`, permitiendo combinar los archivos y sobrescribir únicamente los archivos indicados como actualizados.

Después, desde `frontend/comercio-electronico-web` ejecuta:

```powershell
npm start
```

Asegúrate de tener el backend Spring Boot activo en el puerto 8080 y la base de datos disponible. El proxy de Angular ya está configurado en `proxy.conf.json`.

## Alcance de esta fase

Esta fase implementa consulta, búsqueda, filtros, ordenamiento, paginación y detalle de lectura. La creación, edición y desactivación se desarrollarán en la siguiente fase.
