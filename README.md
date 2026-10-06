# Taller Norte

Sistema de gestión de órdenes de reparación. Esta primera entrega incluye la experiencia de autenticación y una API REST inicial para cuentas y recuperación de contraseña.

## Arquitectura

- `src/`: Vue 3 + Tailwind CSS (interfaz).
- `server/`: Spring Boot + JPA para MySQL (API REST).

## Ejecutar la interfaz

1. Instala dependencias: `npm install`
2. Inicia el proyecto: `npm run dev`
3. Abre `http://localhost:5173`

## Ejecutar la API

La instancia local del proyecto usa el puerto `3307` y la base `taller_norte`. Proporciona la contraseña mediante `DB_PASSWORD` (no se guarda en el repositorio). Después, desde `server/`, ejecuta `mvn spring-boot:run`.

La API expone `POST /api/auth/register`, `POST /api/auth/login` y `POST /api/auth/forgot-password`. Las contraseñas se protegen con BCrypt y los tokens de recuperación se almacenan hasheados y caducan en 30 minutos. Falta conectar el envío del correo a un proveedor transaccional antes de producción.

## Catálogo SEPOMEX

Descarga el TXT oficial de Correos de México, guárdalo localmente como `CPdescargatxt/CPdescarga.txt` (no se versiona) y ejecuta `DB_PASSWORD=tu_clave python3 scripts/importar_sepomex.py CPdescargatxt/CPdescarga.txt`. El importador valida tamaño y encabezado, convierte latin1 a UTF-8, omite aviso/encabezado, inserta lotes de 1,000 y puede ejecutarse nuevamente sin duplicar registros. La migración `V3__talleres_y_cp.sql` crea la tabla, el índice y la relación cliente-taller.
