# Frontend Angular — ComercioPro (Entrega 1)

## Requisitos
- Node.js 26.x (o versión compatible con Angular CLI 22)
- npm 11.x
- Backend Spring Boot iniciado en `http://localhost:8080`

## Instalación y ejecución
Desde `frontend/comercio-electronico-web`:

```powershell
npm install
npm start
```

La aplicación estará en `http://localhost:4200`. El servidor de desarrollo redirige `/api/**` al backend `http://localhost:8080` mediante `proxy.conf.json`; no se requiere configurar CORS para esta ejecución local.

## Incluido en esta entrega
- Diseño responsive de acceso y panel principal.
- Login integrado con `POST /api/v1/auth/login` y el contrato `SesionAutenticada`.
- Sesión almacenada en `sessionStorage`.
- Interceptor Bearer JWT.
- Guards de autenticación y administrador.
- Navegación base para productos, inventario, pedidos y usuarios.

Las pantallas de módulos distintas de login y dashboard son marcadores de navegación en esta primera entrega; todavía no realizan operaciones CRUD.

## Seguridad
El token se mantiene en `sessionStorage`, no en `localStorage`. La protección de rutas del frontend es solo una ayuda de navegación: la autorización real permanece en Spring Security.
