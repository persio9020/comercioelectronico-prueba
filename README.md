# ComercioPro – Sistema de comercio electrónico

Prueba técnica de Ingeniero de Desarrollo. Aplicación web con backend reactivo en Spring Boot y frontend Angular, organizada bajo arquitectura hexagonal.

## Tecnologías

- Java 17 y Spring Boot 4.2.0.
- Spring WebFlux, Reactor y Spring Data R2DBC.
- MySQL 8.4.
- Angular 22, TypeScript y Node.js 26 / npm 11.
- Gradle Wrapper 8.14.3.
- Docker Compose para ejecutar MySQL.

## Requisitos previos

Instala y verifica lo siguiente:

1. **Java JDK 17** (`java -version`).
2. **Node.js 26.x y npm 11.x** (`node -v` y `npm -v`).
3. **Docker Desktop** con Docker Compose activo (`docker --version` y `docker compose version`).
4. Git (opcional, si clonas el repositorio).

No es necesario instalar Gradle globalmente: el proyecto incluye Gradle Wrapper.

## 1. Obtener el proyecto

Clona el repositorio o descarga y extrae el ZIP. Abre una terminal en la carpeta raíz `comercioelectronico-prueba`.

```bash
git clone https://github.com/persio9020/comercioelectronico-prueba.git
cd comercioelectronico-prueba
```

Si ya descargaste el ZIP, omite los comandos anteriores y abre la terminal en la carpeta extraída.

## 2. Configurar e iniciar MySQL

En la raíz del proyecto crea la carpeta `docker` y dentro crea el archivo `.env` (este archivo no se versiona porque contiene credenciales):

```dotenv
MYSQL_ROOT_PASSWORD=CambiaEstaClave
MYSQL_DATABASE=comercio_electronico
MYSQL_USER=comercio_app
MYSQL_PASSWORD=CambiaEstaClaveApp
```

Desde la raíz del proyecto ejecuta:

```bash
docker compose up -d
```

Comprueba que el contenedor esté activo:

```bash
docker compose ps
```

El servicio queda disponible en `localhost:3306`.

### Crear las tablas y datos iniciales

Ejecuta el script `database/comercio_electronico_corregido_v3.sql` sobre el servidor MySQL. Puedes hacerlo desde DBeaver: crea una conexión a `localhost`, puerto `3306`, usuario `root` y la clave definida en `MYSQL_ROOT_PASSWORD`; abre el archivo SQL y ejecútalo completo.

También puedes importarlo desde una terminal (reemplaza `CambiaEstaClave` por la clave que configuraste):

```bash
docker exec -i mysql-comercio-electronico mysql -uroot -pCambiaEstaClave < database/comercio_electronico_corregido_v3.sql
```

El script crea la base `comercio_electronico`, sus tablas y los catálogos/reglas iniciales. Si prefieres utilizar el usuario de aplicación `comercio_app`, asegúrate de que tenga permisos sobre esa base de datos.

## 3. Configurar y ejecutar el backend

El backend lee estas variables de entorno (se configuran en la terminal o en la configuración de ejecución del IDE):

| Variable | Valor para ejecución local |
|---|---|
| `DB_HOST` | `localhost` |
| `DB_PORT` | `3306` |
| `DB_NAME` | `comercio_electronico` |
| `DB_USER` | `comercio_app` (o `root`, según el usuario configurado) |
| `DB_PASSWORD` | Contraseña del usuario MySQL elegido |
| `SEGURIDAD_JWT_SECRET` | Clave secreta propia, larga y segura para firmar los JWT |
| `SEGURIDAD_JWT_EXPIRATION_MILLIS` | `3600000` (opcional; valor predeterminado: una hora) |

**PowerShell (Windows), ejemplo para la sesión actual:**

```powershell
$env:DB_HOST="localhost"
$env:DB_PORT="3306"
$env:DB_NAME="comercio_electronico"
$env:DB_USER="comercio_app"
$env:DB_PASSWORD="CambiaEstaClaveApp"
$env:SEGURIDAD_JWT_SECRET="ReemplazaPorUnaClaveSecretaLargaYPropia"
$env:SEGURIDAD_JWT_EXPIRATION_MILLIS="3600000"
.\gradlew.bat :infraestructura:bootRun
```

**Linux/macOS:**

```bash
export DB_HOST=localhost
export DB_PORT=3306
export DB_NAME=comercio_electronico
export DB_USER=comercio_app
export DB_PASSWORD='CambiaEstaClaveApp'
export SEGURIDAD_JWT_SECRET='ReemplazaPorUnaClaveSecretaLargaYPropia'
export SEGURIDAD_JWT_EXPIRATION_MILLIS=3600000
./gradlew :infraestructura:bootRun
```

El backend inicia en `http://localhost:8080`. No compartas ni publiques las contraseñas o la clave JWT. Si utilizas `root` para la conexión, ajusta `DB_USER` y `DB_PASSWORD` en consecuencia.

## 4. Instalar y ejecutar el frontend

Abre una segunda terminal y ejecuta:

```bash
cd frontend/comercio-electronico-web
npm install
npm start
```

Angular inicia en `http://localhost:4200`. El proxy definido en `proxy.conf.json` redirige las solicitudes `/api` al backend `http://localhost:8080`.

## 5. Acceso a la aplicación

1. Verifica que MySQL, backend y frontend estén en ejecución.
2. Abre `http://localhost:4200` en el navegador.
3. Ingresa con el usuario administrador de prueba creado por el script SQL:

   | Dato | Credencial |
   |---|---|
   | Correo | `admin@comerciopro.com` |
   | Contraseña | `Admin1234` |
   | Rol | `ADMINISTRADOR` |

   Esta cuenta permite probar las opciones administrativas, como la gestión de productos, inventario, usuarios y reportes. El script almacena la contraseña mediante BCrypt; no guarda la clave en texto plano.

4. Para probar el flujo de cliente, registra otro usuario desde la opción de registro de la aplicación. Los usuarios registrados desde el formulario reciben el rol `CLIENTE`.

**Importante:** las credenciales anteriores son únicamente para pruebas y demostración. Cámbialas o elimina esta cuenta antes de desplegar el sistema en un entorno real. Si ejecutas nuevamente el script SQL, la cuenta de prueba se actualiza con estas credenciales iniciales.

## 6. Ejecutar pruebas

Desde la raíz del proyecto:

```powershell
# Windows
.\gradlew.bat test

# Linux/macOS
./gradlew test
```

Para compilar el frontend:

```bash
cd frontend/comercio-electronico-web
npm run build
```

Para ejecutar las pruebas del frontend:

```bash
npm test
```

## 7. Detener los servicios

Desde la raíz del proyecto:

```bash
docker compose down
```

Para eliminar también el volumen de datos de MySQL (esto borra la base de datos del contenedor):

```bash
docker compose down -v
```

## Estructura general

```text
comercioelectronico-prueba/
├── aplicacion/       # Casos de uso y puertos
├── dominio/          # Modelo y reglas del negocio
├── infraestructura/  # API REST, seguridad y persistencia R2DBC
├── frontend/
│   └── comercio-electronico-web/  # Aplicación Angular
├── database/         # Script de creación de base de datos
├── docker/           # Variables locales para Docker (crear .env)
├── docker-compose.yml
├── build.gradle
└── settings.gradle
```

## Funcionalidades principales

- Autenticación mediante JWT y administración de usuarios.
- Gestión y consulta de productos, categorías y marcas.
- Gestión de inventario y movimientos.
- Creación y seguimiento de pedidos, con reglas de descuentos.
- Reportes CSV de productos activos, productos más vendidos y clientes frecuentes.

Para conocer los endpoints y detalles funcionales de algunos módulos, consulta `README-BACKEND-PEDIDOS.md`, `README-INVENTARIO-BACKEND.md` y `README-REPORTES.md`.
