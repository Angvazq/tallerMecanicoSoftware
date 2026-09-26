# Planeación — fase inicial

Fecha de corte: 26 de septiembre de 2026.

## 1. Fases y elementos desarrollados

### Fase 1. Estructura del proyecto

- Se creó un único repositorio con la interfaz en la raíz (`src/`) y el backend en `server/`.
- La interfaz utiliza Vue 3, Vite y Tailwind CSS.
- El backend utiliza Spring Boot, Spring Data JPA, Spring Security y el controlador JDBC de MariaDB.
- Se configuró una instancia local de MariaDB en el puerto `3307`, con la base `taller_norte`.

### Fase 2. Interfaz de autenticación

- Se implementaron las pantallas de inicio de sesión, registro de cuenta y recuperación de contraseña.
- El registro solicita nombre completo, correo, contraseña y rol (`CLIENTE` o `EMPLEADO`).
- Se incorporaron validación nativa de campos, cambio de visibilidad de contraseña, mensajes de error y confirmación visual de operaciones exitosas.
- Vite redirige las solicitudes que comienzan con `/api` al backend local (`http://localhost:8080`).

### Fase 3. API REST de autenticación

- Se creó `POST /api/auth/register` para crear una cuenta.
- Se creó `POST /api/auth/login` para verificar correo y contraseña.
- Se creó `POST /api/auth/forgot-password` para registrar un token de recuperación con validez de 30 minutos.
- Se aplicó validación de solicitud con Bean Validation, normalización del correo y manejo de respuestas HTTP (`201`, `200`, `401` y `409`).

### Fase 4. Datos y seguridad inicial

- Se modelaron las tablas `users` y `password_reset_token`.
- Las contraseñas se guardan usando BCrypt con factor de trabajo 12; no se guardan en texto plano.
- Los tokens de recuperación se generan aleatoriamente, se almacenan con hash SHA-256 y nunca se devuelven en la respuesta de la API.
- Se habilitó CORS para el frontend local y se dejó la API sin sesión de servidor (`STATELESS`).

### Fase 5. Validación realizada

- La interfaz se compiló correctamente con `npm run build`.
- La API se compiló correctamente con Maven.
- La API arrancó correctamente en el puerto `8080` y se conectó a MariaDB 12.3.3.
- Se verificó el inicio de sesión con la cuenta de prueba mediante `POST /api/auth/login`; la respuesta fue `200 OK` y devolvió el usuario con rol `EMPLEADO`.

## 2. Módulos y datos

| Módulo | Estado | Descripción |
|---|---|---|
| Interfaz de autenticación | Terminado | Pantallas responsivas de acceso, registro y recuperación. Consume la API mediante `fetch`. |
| Registro de usuarios | Terminado | Crea cuentas con nombre, correo único, contraseña y rol. |
| Inicio de sesión | Terminado | Comprueba la contraseña mediante BCrypt y retorna los datos no sensibles del usuario. |
| Recuperación de contraseña | Parcial | Genera y guarda un token con expiración. Falta integrar un proveedor de correo y el endpoint para cambiar la contraseña usando dicho token. |
| Configuración de seguridad | Parcial | Incluye BCrypt, CORS y estado sin sesión. Falta emitir y validar JWT, autorización por rol, limitación de intentos y configuración específica de producción. |
| Órdenes de reparación | No iniciado | No existen entidades, API ni pantallas para órdenes en esta fase. |

### Datos persistidos

| Tabla | Campos principales | Uso |
|---|---|---|
| `users` | `id`, `full_name`, `email`, `password_hash`, `role`, `created_at` | Usuarios del sistema. El correo es único. |
| `password_reset_token` | `id`, `user_id`, `token_hash`, `expires_at`, `used_at` | Tokens de recuperación vinculados a un usuario. |

Cuenta de validación existente: `angel@tallernorte.local`, rol `EMPLEADO`. La contraseña no se documenta ni se publica en este archivo.

## 3. Documentación del código generado

### Raíz e interfaz

| Archivo | Descripción |
|---|---|
| `package.json` | Declara Vue, Vite, Tailwind y los comandos `dev`, `build` y `preview`. |
| `vite.config.js` | Configura Vue y Tailwind. Expone el servidor Vite en el puerto 5173 y dirige `/api` hacia el backend en el puerto 8080. |
| `index.html` | Contenedor principal donde Vue monta la aplicación. |
| `src/main.js` | Crea y monta la aplicación Vue en el elemento `#app`. |
| `src/style.css` | Importa Tailwind, define la fuente base y estilos globales mínimos. |
| `src/App.vue` | Componente único de autenticación. Mantiene el estado de pantalla, formulario, rol, errores y envío; llama a los tres endpoints del backend y presenta el resultado. |

### Backend

| Archivo | Descripción |
|---|---|
| `server/pom.xml` | Define Spring Boot 3.5.6 y dependencias web, JPA, seguridad, validación y MariaDB. |
| `server/src/main/java/mx/tallernorte/api/TallerNorteApplication.java` | Punto de inicio de Spring Boot. |
| `server/src/main/java/mx/tallernorte/api/user/User.java` | Entidad JPA para la tabla `users`; contiene campos de usuario y fecha de creación. |
| `server/src/main/java/mx/tallernorte/api/user/UserRole.java` | Enumera los roles permitidos: `CLIENTE` y `EMPLEADO`. |
| `server/src/main/java/mx/tallernorte/api/user/UserRepository.java` | Repositorio JPA para consultar usuarios por correo y detectar duplicados. |
| `server/src/main/java/mx/tallernorte/api/auth/PasswordResetToken.java` | Entidad JPA del token de recuperación, su hash, vencimiento y uso. |
| `server/src/main/java/mx/tallernorte/api/auth/PasswordResetTokenRepository.java` | Repositorio JPA de tokens de recuperación. |
| `server/src/main/java/mx/tallernorte/api/auth/AuthDtos.java` | DTOs de entrada/salida y validaciones para registro, acceso y recuperación. |
| `server/src/main/java/mx/tallernorte/api/auth/AuthController.java` | Controlador REST que implementa el registro, inicio de sesión y solicitud de recuperación. |
| `server/src/main/java/mx/tallernorte/api/config/SecurityConfig.java` | Declara BCrypt, configuración CORS y reglas de acceso HTTP. |
| `server/src/main/resources/application.yml` | Configuración de la conexión de base de datos, JPA y respuestas de error. |
| `README.md` | Resumen de arquitectura, ejecución local y endpoints existentes. |

## 4. Credenciales para base de datos

La configuración actual está en `server/src/main/resources/application.yml`:

- URL: `jdbc:mariadb://127.0.0.1:3307/taller_norte?useSsl=false`
- Usuario: `angel`
- Contraseña: está declarada actualmente en la propiedad `spring.datasource.password` de ese mismo archivo.

**Nota de seguridad:** no es recomendable publicar contraseñas en código versionado. Antes de un despliegue público, se debe reemplazar el valor de `spring.datasource.password` por `${DB_PASSWORD}` y definir `DB_PASSWORD` como secreto del servicio de alojamiento. También se debe rotar la contraseña que se haya incluido en cualquier commit publicado.

## 5. Publicación del sistema

### Backend: Render + MariaDB administrada

Software/servicio recomendado: **Render** para ejecutar el backend y **Aiven for MariaDB** (o MariaDB administrada de DigitalOcean) para la base de datos.

1. Crea una base MariaDB administrada y toma su URL, usuario, contraseña y certificado TLS.
2. Sube este repositorio a GitHub y crea un nuevo **Web Service** en Render enlazado al repositorio.
3. Configura como directorio raíz `server`.
4. Usa el comando de compilación `mvn clean package -DskipTests` y el comando de inicio `java -jar target/api-0.0.1-SNAPSHOT.jar`.
5. En la sección de variables/secretos de Render define `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`. No coloques esos valores en el repositorio.
6. Cambia el origen permitido de CORS en `SecurityConfig.java` por la URL HTTPS del frontend publicado.
7. Verifica en Render la respuesta de `POST /api/auth/login` con una cuenta de prueba antes de poner la URL a disposición de usuarios.

### Frontend: Vercel

Software/servicio recomendado: **Vercel** para publicar la interfaz Vue/Vite.

1. Crea un proyecto en Vercel e importa el repositorio de GitHub.
2. Mantén la raíz del proyecto en la carpeta principal del repositorio.
3. Vercel detectará Vite; usa `npm run build` como comando de compilación y `dist` como carpeta de salida.
4. Para producción, define `VITE_API_URL` con la URL HTTPS de Render y actualiza `src/App.vue` para usar esa variable en lugar de depender únicamente del proxy de desarrollo.
5. Publica el proyecto y copia su URL HTTPS.
6. Actualiza CORS en el backend con esa URL y vuelve a desplegar el backend.
7. Prueba desde Vercel registro, acceso y recuperación; verifica en la base que se creen los datos esperados.

## Pendientes antes de producción

- Retirar y rotar la contraseña versionada.
- Implementar envío de correo y confirmación de cambio de contraseña.
- Implementar JWT y autorización por rol.
- Restringir CORS a la URL final del frontend.
- Añadir pruebas automatizadas para API e interfaz.
- Agregar migraciones de base de datos (por ejemplo, Flyway) en lugar de depender de `ddl-auto: update`.
