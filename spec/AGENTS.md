# Guía del repositorio

## Estructura y organización del proyecto

- `src/` contiene el frontend Vue 3: `App.vue`, `repositories/ApiRepository.js` y `services/TallerFacade.js`.
- `server/src/main/java/mx/tallernorte/api/` contiene la API Spring Boot, organizada por dominio: `auth`, `client`, `status`, `vehicle`, `workshop` y `postal`.
- `server/src/main/resources/db/migration/` almacena las migraciones ordenadas e idempotentes. No modifiques una migración aplicada; agrega el siguiente archivo `V<n>__descripcion.sql`.
- `docker/`, `Dockerfile.*` y `compose.yaml` definen MariaDB, backend y frontend Nginx.
- `scripts/` contiene utilidades como el generador Archify. No versiones `dist/` ni `server/target/`.

## Comandos de desarrollo, compilación y pruebas

- `npm install`: instala Vue, Vite, Tailwind y Archify.
- `npm run dev -- --host 0.0.0.0`: inicia el servidor de desarrollo Vite.
- `npm run build`: genera el frontend para producción.
- `npm run diagram:components`: regenera el diagrama de componentes.
- `cd "server" && mvn test`: compila la API y ejecuta las pruebas disponibles.
- `cd "server" && mvn package`: genera el JAR ejecutable de Spring Boot.
- `docker compose up -d --build`: levanta el sistema completo en `http://localhost:8088/`.

## Estilo y convenciones de código

Usa dos espacios en Vue y JavaScript, y cuatro en Java y SQL. Emplea `camelCase` para variables y métodos, `PascalCase` para clases y componentes, y recursos REST en minúsculas, por ejemplo `/api/clientes`. Documenta métodos públicos con Javadoc o JSDoc breve. Las vistas acceden a datos mediante el Facade y este delega al Repository. No uses `fetch` en componentes.

## Lineamientos de pruebas

Actualmente no existen pruebas automatizadas versionadas. Agrégalas en `server/src/test/java`, replica el paquete de producción y termina sus nombres con `Test`. Antes de entregar, ejecuta `npm run build`, `mvn test` y prueba los endpoints con Docker. Verifica paginación, roles, duplicados, eliminación suave y persistencia.

## Commits y solicitudes de cambio

El historial usa mensajes breves e imperativos en español, como `docs: agregar planeación de fase inicial` o `Fase 02: talleres...`. Mantén cada commit enfocado. La solicitud de cambio debe resumir el comportamiento, listar verificaciones, señalar migraciones o configuración, enlazar incidencias e incluir capturas si cambia la interfaz.

## Seguridad y configuración

Mantén fuera de Git `.env`, archivos de base de datos, resultados de compilación y datos fuente de SEPOMEX. Proporciona secretos mediante variables como `DB_PASSWORD` y `DB_ROOT_PASSWORD`; nunca publiques credenciales ni tokens. Conserva la eliminación suave mediante `deleted_at`; no uses `DELETE` ni `TRUNCATE` para datos funcionales.
