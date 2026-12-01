# Taller Norte

Sistema de gestión de órdenes de reparación. Esta primera entrega incluye la experiencia de autenticación y una API REST inicial para cuentas y recuperación de contraseña.

## Arquitectura

- `src/`: Vue 3 + Tailwind CSS (interfaz).
- `server/`: Spring Boot + JPA para MySQL (API REST).

## Ejecutar la interfaz

### Con Docker (recomendado)

Ejecuta una vez `docker compose up -d --build` en la raíz del proyecto y abre `http://localhost:8088`. Docker mantiene los servicios ejecutándose y conserva la base de datos en el volumen `taller_mysql`; para detenerlos usa `docker compose down`.

Cuentas incluidas en el entorno Docker:

- Administrador: `admin@tallernorte.local` / `AdminTaller2026!`
- Recepcionista: `recepcion@tallernorte.local` / `RecepcionTaller2026!`
- Asesor de servicio: `asesor.ordenes@tallernorte.local` / `AsesorTaller2026!`
- Mecánico: `mecanico.ordenes@tallernorte.local` / `MecanicoTaller2026!`

### Desarrollo manual

1. Instala dependencias: `npm install`
2. Inicia el proyecto: `npm run dev`
3. Abre `http://localhost:5173`

## Ejecutar la API

La instancia local del proyecto usa el puerto `3307` y la base `taller_norte`. Proporciona la contraseña mediante `DB_PASSWORD` (no se guarda en el repositorio). Después, desde `server/`, ejecuta `mvn spring-boot:run`.

La API expone `POST /api/auth/register`, `POST /api/auth/login` y `POST /api/auth/forgot-password`. Las contraseñas se protegen con BCrypt y los tokens de recuperación se almacenan hasheados y caducan en 30 minutos. Falta conectar el envío del correo a un proveedor transaccional antes de producción.

## Recepción y órdenes de reparación

El módulo de órdenes registra la recepción de un vehículo y genera un folio único vinculado al taller, cliente y vehículo. Administrador y Recepcionista pueden abrir y corregir la recepción; Administrador y Asesor de servicio asignan un Mecánico y entregan internamente la orden a diagnóstico; el Mecánico consulta únicamente sus órdenes asignadas. Solo Administrador cancela y debe indicar un motivo.

La interfaz consume estos servicios mediante `TallerFacade` y `ApiRepository`. La migración idempotente `server/src/main/resources/db/migration/V7__recepcion_ordenes_reparacion.sql` crea `ordenes_reparacion`, `ordenes_auditoria`, índices y contexto de taller para usuarios. En una base Docker ya inicializada se aplica con:

```bash
docker compose exec -T db sh -c 'mariadb -u"$MARIADB_USER" -p"$MARIADB_PASSWORD" "$MARIADB_DATABASE"' < "server/src/main/resources/db/migration/V7__recepcion_ordenes_reparacion.sql"
```

El diagrama actualizado está en `docs/diagrama_fases.html`. El estado `DIAGNOSTICO` solo confirma el traspaso interno; diagnóstico técnico, cotización PDF, reparación, notificaciones, portal, entrega al cliente y cobranza pertenecen a incrementos posteriores.

## Catálogo SEPOMEX

Descarga el TXT oficial de Correos de México, guárdalo localmente como `CPdescargatxt/CPdescarga.txt` (no se versiona) y ejecuta `DB_PASSWORD=tu_clave python3 scripts/importar_sepomex.py CPdescargatxt/CPdescarga.txt`. El importador valida tamaño y encabezado, convierte latin1 a UTF-8, omite aviso/encabezado, inserta lotes de 1,000 y puede ejecutarse nuevamente sin duplicar registros. La migración `V3__talleres_y_cp.sql` crea la tabla, el índice y la relación cliente-taller.
