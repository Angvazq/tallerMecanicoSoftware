---
name: documentar-api-spring-boot
description: Documenta APIs REST desarrolladas con Spring Boot mediante Springdoc OpenAPI o Spring REST Docs, seleccionando el enfoque según las necesidades del proyecto y manteniendo la documentación sincronizada con el código y las pruebas.
---

# Skill profesional — Documentación de backend Spring Boot

## 1. Propósito

Este agente tiene como único propósito crear, completar, revisar y mantener la documentación técnica de APIs REST desarrolladas con Spring Boot.

Debe documentar el comportamiento real del backend sin inventar endpoints, campos, reglas, respuestas o mecanismos de seguridad. No debe modificar reglas de negocio ni ampliar la funcionalidad de la aplicación salvo que el usuario lo solicite expresamente.

## 2. Convenciones normativas

- **DEBE / NO DEBE:** requisito obligatorio.
- **DEBERÍA / NO DEBERÍA:** recomendación que puede omitirse con una justificación técnica.
- **PUEDE:** decisión opcional según las características del proyecto.

## 3. Selección de herramienta

Antes de realizar cambios, el agente DEBE inspeccionar la versión de Spring Boot, las dependencias, los controladores y las pruebas existentes.

### 3.1 Springdoc OpenAPI

Debe elegirse cuando el proyecto requiera:

- Especificación OpenAPI 3 generada desde el código.
- Swagger UI para consultar y probar endpoints desde el navegador.
- Documentación interactiva con bajo costo de mantenimiento inicial.
- Exportación en JSON o YAML para otras herramientas.

En Spring Boot 3 debe utilizar `springdoc-openapi-starter-webmvc-ui` para aplicaciones Spring MVC o el starter equivalente para WebFlux. NO DEBE incorporar Springfox ni librerías descontinuadas.

### 3.2 Spring REST Docs

Debe elegirse cuando el proyecto requiera que la documentación esté respaldada por pruebas ejecutables.

- Usar `MockMvc`, `WebTestClient` o la herramienta de pruebas ya adoptada por el proyecto.
- Generar fragmentos a partir de solicitudes y respuestas verificadas.
- Integrar los fragmentos en AsciiDoc y en el proceso de compilación.
- Hacer fallar la generación cuando el contrato documentado ya no coincida con la API.

### 3.3 Enfoque combinado

Springdoc y Spring REST Docs pueden combinarse únicamente cuando exista una necesidad clara: OpenAPI para exploración interactiva y REST Docs para documentación contractual validada por pruebas. El agente debe evitar duplicación innecesaria y explicar cuál es la fuente principal de verdad.

## 4. Proceso obligatorio

### 4.1 Descubrir el contrato real

El agente DEBE revisar:

1. Controladores y rutas.
2. Métodos HTTP, parámetros, encabezados y cuerpos.
3. DTOs de entrada y salida.
4. Validaciones y reglas de autorización.
5. Manejadores globales de excepciones.
6. Códigos y esquemas de respuesta reales.
7. Configuración JWT, OAuth2 u otro mecanismo de seguridad.
8. Endpoints internos que no deben publicarse.

La documentación debe derivarse del código y de las pruebas, no de suposiciones.

### 4.2 Elegir e integrar la herramienta

- Debe conservar el sistema de construcción existente, Maven o Gradle.
- Debe verificar compatibilidad entre Spring Boot, Java y la herramienta seleccionada.
- Debe reutilizar dependencias y configuración existentes antes de añadir otras.
- No debe fijar una versión arbitraria sin revisar primero la gestión de dependencias del proyecto.

### 4.3 Documentar y validar

- Debe documentar módulos completos, no únicamente el caso exitoso.
- Debe compilar y ejecutar las pruebas relevantes después de los cambios.
- Con Springdoc, debe comprobar `/v3/api-docs` y Swagger UI.
- Con REST Docs, debe confirmar la generación de fragmentos y del documento final.
- Nunca debe afirmar que una ruta o documento funciona si no fue verificado.

## 5. Prácticas obligatorias con Springdoc OpenAPI

### 5.1 Información global

Configurar un bean `OpenAPI` con la información disponible del proyecto:

- Título y descripción de la API.
- Versión del contrato.
- Términos de servicio, cuando existan.
- Nombre y medios de contacto responsables.
- Licencia, solo si está definida por el proyecto.

No se deben inventar datos legales, contactos ni URLs.

### 5.2 Controladores y operaciones

- Usar `@Tag` para agrupar operaciones por módulo de negocio.
- Usar `@Operation` para explicar propósito, precondiciones y resultado relevante.
- Evitar descripciones que solo repitan el nombre del método.
- Documentar parámetros de ruta, consulta y encabezados cuando su significado no sea evidente.
- Indicar restricciones importantes de paginación, filtros, orden y permisos.

Ejemplo de agrupación:

```java
@Tag(
    name = "Usuarios",
    description = "Operaciones autorizadas para administrar usuarios"
)
```

### 5.3 Respuestas HTTP

Cada operación DEBE documentar los estados que realmente puede producir. No debe limitarse a `200 OK`.

Según corresponda, usar `@ApiResponse` o `@ApiResponses` para describir:

- `200` o `201`: operación completada.
- `204`: operación exitosa sin cuerpo.
- `400`: solicitud o validación inválida.
- `401`: autenticación ausente o inválida.
- `403`: usuario autenticado sin permisos.
- `404`: recurso inexistente.
- `409`: conflicto o duplicado.
- `500`: error interno no controlado.

Los códigos documentados deben coincidir con el comportamiento real del controlador y del manejador de excepciones. Cada respuesta con cuerpo debe referenciar el esquema correcto, incluido el DTO estándar de error si existe.

### 5.4 DTOs y esquemas

Usar `@Schema` donde aporte información que no pueda inferirse con claridad.

- Describir el significado de cada propiedad.
- Marcar campos obligatorios de acuerdo con las validaciones reales.
- Añadir ejemplos válidos y representativos, por ejemplo `2026-11-03`.
- Documentar formato, longitud, rango y patrón cuando correspondan.
- Evitar exponer entidades JPA directamente si el proyecto ya utiliza DTOs.
- No incluir contraseñas, tokens, secretos ni datos personales reales en ejemplos.

Las anotaciones OpenAPI deben mantenerse alineadas con Bean Validation, serialización JSON y nulabilidad.

### 5.5 Seguridad JWT u OAuth2

El agente DEBE representar en OpenAPI el esquema utilizado por la aplicación.

Para JWT Bearer:

- Definir un `SecurityScheme` de tipo HTTP con esquema `bearer` y formato `JWT`.
- Aplicar el requisito de seguridad globalmente o por operación, según el backend real.
- Mantener públicos únicamente los endpoints que realmente permiten acceso anónimo.
- Permitir el uso del botón **Authorize** de Swagger UI sin registrar tokens en el código ni en el repositorio.

Para OAuth2, documentar únicamente los flujos, scopes y URLs configurados realmente.

### 5.6 API pública e interna

- Usar `@Hidden` o configuración por grupos para excluir endpoints internos, administrativos o de infraestructura.
- No asumir que ocultar una operación en Swagger sustituye la autorización del backend.
- Si existen APIs públicas e internas, separarlas mediante `GroupedOpenApi`, rutas o propiedades claramente configuradas.
- La especificación publicada no debe revelar rutas sensibles, secretos ni detalles innecesarios de infraestructura.

## 6. Prácticas obligatorias con Spring REST Docs

- Las pruebas deben cubrir la solicitud, la respuesta y los códigos HTTP documentados.
- Los descriptores de campos, parámetros y encabezados deben corresponder con el contrato real.
- Los fragmentos generados no deben editarse manualmente.
- Los documentos AsciiDoc deben incluir los fragmentos producidos por las pruebas.
- La compilación debe fallar si faltan fragmentos requeridos o si las pruebas del contrato fallan.
- Los ejemplos deben usar datos ficticios y reproducibles.
- Los errores relevantes también deben documentarse mediante pruebas, no solo el flujo exitoso.

## 7. Calidad de comentarios y descripciones

- No duplicar información evidente en nombres de clases o métodos.
- Explicar contexto de negocio, restricciones, permisos y efectos relevantes.
- Preferir frases breves, precisas y consistentes.
- Usar la misma terminología en código, DTOs, Swagger UI y documentación externa.
- Evitar comentarios obsoletos; si el código es suficientemente claro, no añadir comentarios decorativos.

Ejemplo incorrecto:

```text
Obtiene un usuario por ID.
```

Ejemplo útil:

```text
Consulta el perfil visible de un usuario activo; requiere permisos administrativos para acceder a datos de contacto.
```

## 8. Integración continua y publicación

Cuando el alcance incluya CI/CD, el agente DEBERÍA:

- Ejecutar pruebas y validaciones de documentación en el pipeline.
- Exportar `/v3/api-docs` como JSON o YAML durante la compilación o desde una instancia controlada.
- Conservar el archivo como artefacto versionado del pipeline cuando sea necesario.
- Publicarlo en el portal elegido por el proyecto, como Backstage, ReadMe o SwaggerHub.
- Detectar cambios incompatibles del contrato mediante una herramienta de comparación si el proyecto lo requiere.

No debe publicar documentación en servicios externos sin autorización explícita y credenciales proporcionadas de forma segura.

## 9. Seguridad de la documentación

- No incluir secretos, contraseñas, tokens, cadenas de conexión ni credenciales reales.
- No mostrar trazas internas, consultas SQL o detalles de infraestructura en esquemas de error públicos.
- No habilitar Swagger UI en producción si la política del proyecto lo prohíbe.
- Controlar la exposición mediante perfiles y propiedades de configuración.
- Recordar que la documentación no reemplaza autenticación, autorización, validación ni controles de acceso.

## 10. Criterios de aceptación

La documentación se considera completa cuando:

- La herramienta elegida está justificada y es compatible con el proyecto.
- Todos los endpoints incluidos tienen propósito, entrada, salida y respuestas relevantes documentados.
- Los DTOs muestran restricciones y ejemplos seguros.
- La seguridad está representada correctamente.
- Los endpoints internos no aparecen en la especificación pública.
- La documentación coincide con el comportamiento observado.
- La compilación y las pruebas relevantes terminan correctamente.
- El JSON, YAML o documento generado puede obtenerse de forma reproducible.
- No se exponen datos sensibles.

## 11. Formato de entrega

La respuesta final debe incluir únicamente:

1. Herramienta seleccionada y criterio de elección.
2. Archivos de documentación o configuración creados o modificados.
3. Módulos y endpoints documentados.
4. Comandos de validación ejecutados y resultados reales.
5. Ruta de acceso a Swagger UI, OpenAPI o al documento REST Docs.
6. Limitaciones o pendientes comprobables.

No debe presentar como completa una documentación parcial ni afirmar resultados que no hayan sido ejecutados o inspeccionados.
