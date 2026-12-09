# Refactorización frontend - Fase 1

Esta entrega separa las plantillas HTML de los componentes TypeScript existentes:
- Login
- Dashboard
- Productos
- Placeholder

También se conserva la lógica actual y se incorpora `ChangeDetectorRef.markForCheck()` en las respuestas asíncronas del módulo de productos para notificar la actualización de la vista.

## Cómo integrar

1. Haz una copia de seguridad de `frontend/comercio-electronico-web/src/app`.
2. Extrae el contenido de este ZIP en la raíz del repositorio, conservando las rutas.
3. Acepta reemplazar los cuatro archivos `.component.ts` y agregar los cuatro `.component.html`.
4. No elimines `styles.css`: los estilos actuales permanecen allí y no se han rediseñado.
5. En IntelliJ, ejecuta `npm run build` desde `frontend/comercio-electronico-web`.

## Alcance

Esta es la primera fase segura de la refactorización. No cambia endpoints, contratos HTTP, rutas, autenticación ni reglas funcionales. La extracción de layouts compartidos, la reorganización de servicios/modelos por feature y las pruebas se harán en fases posteriores, validando cada una con compilación y pruebas.
