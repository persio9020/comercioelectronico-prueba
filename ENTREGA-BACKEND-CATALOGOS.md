# Entrega backend – consulta de categorías y marcas

## Alcance

Se agregan endpoints de solo lectura para alimentar los selectores del formulario de productos. No se agregan tablas ni se modifican las reglas de creación/actualización de productos.

## Endpoints

- `GET /api/v1/categorias`: devuelve únicamente categorías no eliminadas lógicamente cuyo estado es `ACTIVA` y cuyo estado de catálogo está habilitado (`activo = TRUE`). Ordenadas por nombre.
- `GET /api/v1/marcas`: devuelve únicamente marcas con `activa = TRUE`. Ordenadas por nombre.

Ambos endpoints son públicos de solo lectura, en consistencia con la consulta pública de productos existente. Las operaciones de escritura de productos continúan protegidas para `ADMINISTRADOR`.

## Respuestas

`GET /api/v1/categorias`:

```json
[
  {
    "id": 1,
    "nombre": "Electrónica",
    "descripcion": "Productos electrónicos",
    "estadoId": 1,
    "estadoCodigo": "ACTIVA",
    "estadoNombre": "Activa"
  }
]
```

`GET /api/v1/marcas`:

```json
[
  {
    "id": 1,
    "nombre": "Nokia",
    "descripcion": "Dispositivos y tecnología",
    "activa": true
  }
]
```

Las respuestas son arreglos JSON. Si no existen registros activos, se devuelve `[]` con HTTP 200.

## Arquitectura

- Aplicación: `ConsultarCatalogosUseCase`, `ConsultaCatalogosPort`, `ConsultarCatalogos`.
- Infraestructura: `ConsultaCatalogosR2dbcAdapter` y `CatalogoController`.
- Configuración: registro del caso de uso en `ConfiguracionProductosInventario`.
- Seguridad: se permite GET a `/api/v1/categorias` y `/api/v1/marcas`.

Se reutilizan `Categoria`, `Marca`, `EstadoCategoria` y `MapeadorCatalogos` existentes, así como las tablas existentes `categorias`, `estados_categorias` y `marcas`.

## Validación

La compilación no pudo ejecutarse en el entorno de preparación porque el Gradle Wrapper requiere descargar Gradle 8.14.3 y el entorno no tiene acceso de red (`UnknownHostException: services.gradle.org`). Ejecutar en el equipo de desarrollo:

```powershell
.\gradlew.bat :infraestructura:compileJava
.\gradlew.bat test
```

Luego iniciar el backend y probar:

```powershell
Invoke-RestMethod http://localhost:8080/api/v1/categorias
Invoke-RestMethod http://localhost:8080/api/v1/marcas
```
