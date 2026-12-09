# CRUD de productos - ComercioPro

Esta entrega agrega al frontend Angular las operaciones de creación, actualización y desactivación lógica de productos, utilizando los endpoints existentes del backend.

## Archivos incluidos

- `frontend/comercio-electronico-web/src/app/core/models/producto.model.ts`
  - Agrega el contrato `ProductoSolicitud` para POST y PUT.
- `frontend/comercio-electronico-web/src/app/core/services/producto.service.ts`
  - Agrega `crear`, `actualizar` y `desactivar`.
- `frontend/comercio-electronico-web/src/app/features/productos/productos.component.ts`
  - Agrega el estado y las acciones del formulario CRUD.
- `frontend/comercio-electronico-web/src/app/features/productos/productos.component.html`
  - Agrega botón Nuevo producto, acciones de editar/desactivar y formulario modal.
- `frontend/comercio-electronico-web/src/app/features/productos/productos.component.css`
  - Estilos específicos del formulario y mensajes CRUD.

## Integración

1. Descomprimir el ZIP en la raíz del repositorio, conservando las rutas.
2. Aceptar la combinación/reemplazo de los cinco archivos indicados.
3. Desde `frontend/comercio-electronico-web`, ejecutar `npm run build`.
4. Si compila correctamente, iniciar el frontend con `npm start`.

## Endpoints utilizados

- `POST /api/v1/productos`
- `PUT /api/v1/productos/{id}`
- `DELETE /api/v1/productos/{id}`

El DELETE corresponde a desactivación lógica y devuelve HTTP 204. Las operaciones de escritura están restringidas por el backend al rol `ADMINISTRADOR`; por eso el botón de creación y las acciones de edición/desactivación solo se muestran a administradores.

## Prueba funcional sugerida

1. Iniciar backend y base de datos.
2. Iniciar sesión con un usuario administrador.
3. Crear un producto con SKU único, nombre, precio, categoría y marca.
4. Confirmar que aparece en el listado.
5. Editar su nombre o precio y guardar.
6. Desactivarlo y confirmar que el backend acepta la operación. La lista consulta nuevamente los productos y el producto desactivado dejará de aparecer si el endpoint de búsqueda filtra los inactivos por defecto.

La compilación no se pudo ejecutar en este entorno porque el ZIP fuente no incluye `node_modules`. Debe validarse con `npm run build` en el entorno local antes de integrar o publicar.
