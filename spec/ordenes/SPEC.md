# SPEC: ORD-001 — Recepción y traspaso interno de vehículos

Estado: validada

## Solicitud y alcance

Registrar la recepción de un vehículo, generar una orden con folio vinculada al cliente, vehículo y taller, permitir su consulta y corrección, asignar un responsable, entregarla internamente al área de diagnóstico y conservar auditoría.

Incluido: recepción, evidencia fotográfica opcional, folio único, listado y detalle, corrección previa al diagnóstico, asignación, traspaso a diagnóstico, cancelación administrativa con motivo, autorización por rol y taller, Vue → Facade → Repository RESTful, documentación y diagrama Archify.

Excluido: diagnóstico técnico, cotización y PDF, intervalos, reparación, notificaciones, portal de cliente, entrega al cliente y cobranza. Son módulos posteriores según el límite explícito del incremento.

## Requisitos y reglas

- `ORD-REQ-001`: Recepcionista o Administrador registra una orden para un cliente y vehículo activos del mismo taller.
- `ORD-REQ-002`: El sistema genera un folio único y audita la apertura.
- `ORD-REQ-003`: Administrador, Recepcionista y Asesor de servicio consultan las órdenes de su taller; el Mecánico consulta únicamente las asignadas a él.
- `ORD-REQ-004`: Recepcionista o Administrador corrige los datos de ingreso mientras la orden no esté en diagnóstico ni cancelada.
- `ORD-REQ-005`: Asesor de servicio o Administrador asigna un Mecánico habilitado del mismo taller.
- `ORD-REQ-006`: Asesor de servicio o Administrador entrega internamente una orden asignada al área de diagnóstico.
- `ORD-REQ-007`: Administrador cancela una orden con motivo obligatorio sin eliminarla.
- `ORD-BR-001`: El vehículo debe pertenecer al cliente seleccionado; cliente, vehículo, taller y usuarios deben estar habilitados.
- `ORD-BR-002`: Las transiciones válidas son `RECEPCION → ASIGNADA → DIAGNOSTICO` y cualquier estado no cancelado puede pasar a `CANCELADA` por Administrador.
- `ORD-BR-003`: Toda escritura registra usuario, instante, acción y detalle de auditoría.
- `ORD-BR-004`: No se usa borrado físico y no se alteran órdenes cerradas de módulos futuros.

## Criterios de aceptación

- `ORD-AC-001`: Dado un cliente y vehículo activos del taller, cuando un rol autorizado registra la recepción, entonces recibe HTTP 201 con folio y la orden queda persistida y auditada.
- `ORD-AC-002`: Dado un vehículo ajeno, desactivado o no perteneciente al cliente, cuando se intenta abrir una orden, entonces el backend rechaza la operación sin persistirla.
- `ORD-AC-003`: Dada una orden en recepción o asignada, cuando Recepcionista o Administrador corrige el ingreso, entonces se actualiza y audita; en diagnóstico o cancelada se rechaza.
- `ORD-AC-004`: Dado un Mecánico habilitado del mismo taller, cuando Asesor o Administrador lo asigna, entonces la orden queda `ASIGNADA`; un usuario ajeno se rechaza.
- `ORD-AC-005`: Dada una orden asignada, cuando Asesor o Administrador confirma el traspaso, entonces queda `DIAGNOSTICO` con fecha y auditoría.
- `ORD-AC-006`: Dada una orden no cancelada, cuando Administrador informa un motivo y cancela, entonces queda `CANCELADA`, permanece consultable y se audita.
- `ORD-AC-007`: La interfaz muestra estados de carga, error, vacío y éxito, y consume datos exclusivamente mediante Facade y Repository.

## Contrato y datos

- `POST /api/ordenes`: alta multipart con JSON de recepción y evidencia opcional.
- `GET /api/ordenes`: listado paginado, filtro por estado y orden permitido.
- `GET /api/ordenes/{id}`: detalle con asociaciones y evidencia disponible.
- `PUT /api/ordenes/{id}/ingreso`: corrección multipart previa al diagnóstico.
- `PATCH /api/ordenes/{id}/responsable`: asignación de Mecánico.
- `PATCH /api/ordenes/{id}/entregar-diagnostico`: transición interna condicionada.
- `PATCH /api/ordenes/{id}/cancelar`: cancelación administrativa con motivo.
- `GET /api/ordenes/responsables`: Mecánicos habilitados del taller del usuario.

Tablas: `ordenes_reparacion`, `ordenes_auditoria`; relación de taller en `users`. Índices en folio, taller/estado/fecha, vehículo y responsable. Los importes y cotizaciones no forman parte de estas tablas en este incremento.

## Tareas y validación

- `ORD-TASK-001 → AC-001..006`: migración, entidades, repositorios, servicio transaccional y controlador REST.
- `ORD-TASK-002 → AC-007`: Repository, Facade y vista Vue de órdenes.
- `ORD-TASK-003`: diagrama Archify, documentación de fase y progreso.
- `ORD-TEST-001`: compilación Maven y pruebas de servicio/transiciones.
- `ORD-TEST-002`: compilación Vite.
- `ORD-TEST-003`: Docker, llamadas REST autorizadas y consultas MariaDB.
- `ORD-TEST-004`: verificación del HTML Archify y revisión de secretos/diff.

## Riesgos y decisiones

- `ORD-DEC-001`: El folio usa fecha y un identificador aleatorio no predecible con restricción única; evita depender de un contador no atómico.
- `ORD-DEC-002`: La autorización se aplica en el servicio y filtra por taller; ocultar botones en Vue no sustituye el control del backend.
- `ORD-DEC-003`: La evidencia se limita a imágenes válidas de 15 MB, siguiendo los controles existentes.
- La base actual no usa Flyway en tiempo de ejecución; la migración idempotente se incorpora al init de Docker y se aplicará explícitamente al volumen local durante la validación.
