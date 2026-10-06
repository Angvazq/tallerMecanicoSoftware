# Fase 02 — Registro de clientes

| Elemento | Estado | Resultado |
|---|---|---|
| Roles autorizados | Completo | Se añadieron `ADMINISTRADOR` y `RECEPCIONISTA`; backend verifica el rol vigente en cada alta. |
| Sesión de acceso | Completo | El inicio de sesión entrega token opaco de 8 horas para peticiones protegidas. |
| Facade y Repository Vue | Completo | `App.vue` usa exclusivamente `TallerFacade`; el Facade delega las solicitudes REST a `ApiRepository`. |
| Formulario de clientes | Completo | Incluye datos personales, contacto, teléfonos, correos, fotografía y dirección. |
| Validación frontend | Completo | Usa tipos HTML, longitudes, patrones, edad/fecha y límite local de imagen de 15 MB. |
| Validación backend | Completo | Revalida Bean Validation, coherencia edad-fecha, tamaño/MIME/firma de imagen y autorización. |
| Persistencia de fotografía | Completo | Se guarda como `LONGBLOB` con su tipo de contenido. |
| Prevención de duplicados | Completo | Preconsulta y restricciones únicas para email personal/laboral y teléfonos; conflicto devuelve 409. |
| Migración MySQL | Completo | `server/src/main/resources/db/migration/V2__create_clientes.sql` crea `clientes` e índices únicos. |
| Diagrama de componentes | Completo | `docs/diagrama_componentes_fase_02.html` muestra el flujo y `docs/diagrama_componentes_archify.json` contiene el árbol generado con Archify. |
| Paquete archify | Completo | Instalado en las dependencias npm del proyecto. |
| Envío de correo de recuperación | Pendiente | Corresponde al módulo previo y requiere proveedor transaccional. |
| JWT persistente y cierre de sesión | Pendiente | La fase usa tokens opacos en memoria para autorización local. |

## Pruebas ejecutadas

| Caso | Resultado |
|---|---|
| Login como Administrador | Completo: autenticación correcta y acceso permitido. |
| Alta como Administrador | Completo: HTTP 201 y mensaje `Registro guardado exitosamente`. |
| Login como Recepcionista | Completo: autenticación correcta y acceso permitido. |
| Alta como Recepcionista | Completo: HTTP 201 y mensaje `Registro guardado exitosamente`. |
| Duplicado por email/teléfono | Completo: HTTP 409 con mensaje de rechazo. |
| Consulta MySQL | Completo: se confirmaron los dos clientes de prueba en `clientes`. |

## Continuación: talleres, clientes por taller y código postal

| Elemento | Estado | Resultado |
|---|---|---|
| Catálogo SEPOMEX | Completo | `scripts/importar_sepomex.py` valida tamaño y encabezado, lee latin1, trabaja en lotes de 1,000, inserta UTF-8 de forma idempotente y muestra el total. |
| Tabla e índice postal | Completo | `codigos_postales` guarda CP, colonia, tipo, municipio y estado; la clave primaria evita repetidos y `idx_codigos_postales_cp` acelera la búsqueda. |
| Búsqueda REST de CP | Completo | `GET /api/codigos-postales/{cp}` sigue el flujo Vue → `TallerFacade` → `ApiRepository` → `PostalCodeRepository`; devuelve estado, municipio y colonias. |
| Dirección asistida | Completo | Clientes y talleres consultan al quinto dígito, bloquean estado/municipio en CP verificado y muestran colonias; un CP inexistente permite captura manual marcada no verificada. |
| Validación postal servidor | Completo | Cuando el CP existe, el backend rechaza combinaciones CP/colonia/municipio/estado no presentes en SEPOMEX. |
| Módulo Talleres | Completo | Solo Administrador puede crear talleres con dirección, razón social, teléfono, RFC, correo y fotografía validada. |
| Duplicados y RFC | Completo | RFC único y nombre+dirección únicos en MySQL; frontend y backend informan conflictos. La fecha del RFC físico/moral se valida. |
| Cliente por taller | Completo | `clientes.taller_id` es FK; la migración asigna los clientes existentes al taller general sin pérdida de datos. |
| Consulta y detalle | Completo | Filtro por taller/estatus, orden seguro y paginación máxima de 10; la cuadrícula muestra nombre/foto y abre detalle completo. |
| Edición y cambio de taller | Completo | El formulario reutiliza el flujo protegido; exclusión del mismo ID en duplicados y endpoint de traslado. |
| Suspensión | Completo | Estado activo/suspendido sin borrado; botón oculto a Recepcionista y verificación 403 en backend. |
| Documentación de código | Completo | Los métodos nuevos tienen comentarios breves que explican su responsabilidad y validaciones. |
| Pruebas reales | Completo | SEPOMEX: 158,308 filas, 0 duplicados al reejecutar y CP 01000 con “San Ángel / Álvaro Obregón”. REST: altas, duplicados, RFC inválido, CP inconsistente, traslado, suspensión y roles verificados. |
| Publicación | Pendiente | Fuera del alcance funcional de esta fase. |
