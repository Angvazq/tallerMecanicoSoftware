# Progreso del proyecto

## Fase 02 — estado actual

| Área | Estado | Evidencia |
|---|---|---|
| Autenticación y roles | Completo | Sesión opaca y autorización de Administrador/Recepcionista en el backend. |
| Clientes | Completo | Alta, edición, consulta, cambio de taller, prevención de duplicados y suspensión administrativa. |
| Talleres | Completo | Alta exclusiva de Administrador con RFC, dirección y foto validados. |
| SEPOMEX | Completo | Importación repetible y búsqueda REST para autocompletar direcciones. |
| Interfaz | Completo | Vue consume datos solo mediante Facade y Repository RESTful. |
| Recuperación por correo | Pendiente | Requiere configurar un proveedor transaccional. |

## Incremento — Recepción y traspaso interno

| Área | Estado | Evidencia |
|---|---|---|
| Folio y recepción | Completo | Orden vinculada a taller, cliente y vehículo; captura kilometraje, combustible, motivo, condiciones y evidencia opcional. |
| Roles y taller | Completo | Administrador, Recepcionista, Asesor de servicio y Mecánico tienen permisos backend diferenciados y aislamiento por taller. |
| Corrección de ingreso | Completo | Solo Administrador/Recepcionista y únicamente antes de diagnóstico o cancelación. |
| Asignación y traspaso | Completo | Asesor/Administrador asigna un Mecánico habilitado y confirma la entrega interna a diagnóstico. |
| Cancelación | Completo | Solo Administrador, con motivo obligatorio y sin borrar historial. |
| Auditoría | Completo | Apertura, corrección, asignación, traspaso y cancelación quedan en `ordenes_auditoria`. |
| Interfaz | Completo | Tabla, filtros, formulario y ficha Vue mediante Facade → Repository RESTful. |
| Diagrama | Completo | `docs/diagrama_fases.html` y modelo `docs/diagrama_componentes_archify.json`. |
| Diagnóstico y cotización PDF | Pendiente | Siguiente incremento según el límite funcional solicitado. |
| Reparación, notificaciones, portal, entrega y cobranza | Pendiente | Módulos posteriores. |
