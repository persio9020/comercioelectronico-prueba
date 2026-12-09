# Integración del módulo Usuarios

Este parche está alineado con `UsuarioController` y los modelos de aplicación del backend del ZIP fuente compartido.

## Archivos
- `src/app/core/models/usuario.model.ts`
- `src/app/core/services/usuario.service.ts`
- `src/app/features/usuarios/usuarios.component.ts`
- `src/app/features/usuarios/usuarios.component.html`
- `src/app/features/usuarios/usuarios.component.css`

## Ruta
Agrega esta ruta a `app.routes.ts` sin reemplazar las rutas existentes:

```ts
{
  path: 'usuarios',
  canActivate: [authGuard],
  loadComponent: () => import('./features/usuarios/usuarios.component')
    .then(m => m.UsuariosComponent)
},
```

El menú Usuarios debe seguir mostrándose solo a administradores. El backend también protege el listado y las operaciones administrativas.

## Endpoints verificados
- `POST /api/v1/usuarios` registro público; el backend asigna inicialmente rol CLIENTE y estado ACTIVO.
- `GET /api/v1/usuarios?texto=&estado=&pagina=0&tamano=20` listado paginado (administrador).
- `GET /api/v1/usuarios/{id}` consulta (administrador o propio usuario).
- `PUT /api/v1/usuarios/{id}` actualización de nombre, apellido y correo.
- `DELETE /api/v1/usuarios/{id}` desactiva (estado INACTIVO).
- `PATCH /api/v1/usuarios/{id}/estado` body `{ "codigoEstado": "ACTIVO" | "INACTIVO" }`.
- `PATCH /api/v1/usuarios/{id}/roles` body `{ "nombreRol": "CLIENTE" | "ADMINISTRADOR" }`.
- `GET /api/v1/usuarios/me/roles` roles de la sesión actual.

## Consideraciones
- El endpoint de registro no permite escoger roles: el backend asigna CLIENTE automáticamente. La asignación de ADMINISTRADOR se hace después mediante el endpoint PATCH de roles y solo por un administrador.
- Asignar rol es aditivo; el backend no elimina roles existentes.
- No hay endpoint de borrado físico.
- El parámetro de filtro `estado` del controller se pasa al modelo `FiltroUsuarios.codigoEstado`.
- La lista usa tamaño de página 10 (el backend admite 1–100).
- Las validaciones de negocio y autorización definitivas permanecen en el backend.

## Validar
Ejecutar `npm run build` desde `frontend/comercio-electronico-web`.
