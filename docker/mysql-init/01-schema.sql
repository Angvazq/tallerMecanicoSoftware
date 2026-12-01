-- Esquema inicial autocontenido para Docker Compose.
CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY, full_name VARCHAR(120) NOT NULL,
  email VARCHAR(254) NOT NULL UNIQUE, password_hash VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL, created_at DATETIME(6) NOT NULL
);
CREATE TABLE IF NOT EXISTS password_reset_token (
  id BIGINT AUTO_INCREMENT PRIMARY KEY, user_id BIGINT NOT NULL, token_hash VARCHAR(255) NOT NULL,
  expires_at DATETIME(6) NOT NULL, used_at DATETIME(6) NULL,
  CONSTRAINT fk_reset_user FOREIGN KEY (user_id) REFERENCES users(id)
);
CREATE TABLE IF NOT EXISTS codigos_postales (
  cp CHAR(5) NOT NULL, colonia VARCHAR(150) NOT NULL, tipo_asentamiento VARCHAR(100) NOT NULL,
  municipio VARCHAR(150) NOT NULL, estado VARCHAR(150) NOT NULL,
  PRIMARY KEY(cp,colonia,municipio,estado), INDEX idx_codigos_postales_cp(cp)
);
CREATE TABLE IF NOT EXISTS talleres (
  id BIGINT AUTO_INCREMENT PRIMARY KEY, nombre VARCHAR(150) NOT NULL, calle VARCHAR(255) NOT NULL,
  colonia VARCHAR(150) NOT NULL, municipio VARCHAR(150) NOT NULL, estado VARCHAR(150) NOT NULL,
  cp CHAR(5) NOT NULL, razon_social VARCHAR(180) NOT NULL, telefono VARCHAR(20) NOT NULL,
  rfc VARCHAR(13) NOT NULL, email VARCHAR(254) NOT NULL, foto LONGBLOB NOT NULL,
  foto_tipo VARCHAR(100) NOT NULL, created_at DATETIME(6) NOT NULL,
  UNIQUE KEY uk_taller_rfc(rfc), UNIQUE KEY uk_taller_nombre_direccion(nombre,calle,colonia,municipio,estado,cp)
);
CREATE TABLE IF NOT EXISTS clientes (
  id BIGINT AUTO_INCREMENT PRIMARY KEY, full_name VARCHAR(120) NOT NULL,
  alternate_contact_name VARCHAR(120) NOT NULL, age INT NOT NULL, birth_date DATE NOT NULL,
  personal_phone VARCHAR(20) NOT NULL, work_phone VARCHAR(20) NOT NULL,
  email VARCHAR(254) NOT NULL, work_email VARCHAR(254) NULL, photo_data LONGBLOB NOT NULL,
  photo_content_type VARCHAR(100) NOT NULL, street VARCHAR(255) NOT NULL,
  neighborhood VARCHAR(120) NOT NULL, municipality VARCHAR(120) NOT NULL, state VARCHAR(120) NOT NULL,
  postal_code VARCHAR(10) NOT NULL, created_at DATETIME(6) NOT NULL, taller_id BIGINT NOT NULL,
  estatus VARCHAR(12) NOT NULL DEFAULT 'ACTIVO',
  UNIQUE KEY uk_clientes_email(email), UNIQUE KEY uk_clientes_work_email(work_email),
  UNIQUE KEY uk_clientes_personal_phone(personal_phone), UNIQUE KEY uk_clientes_work_phone(work_phone),
  CONSTRAINT fk_clientes_taller FOREIGN KEY (taller_id) REFERENCES talleres(id)
);
INSERT IGNORE INTO talleres(nombre,calle,colonia,municipio,estado,cp,razon_social,telefono,rfc,email,foto,foto_tipo,created_at)
VALUES ('Taller general','Sin dirección','No verificada','No verificado','No verificado','00000','Taller general','0000000000','XAXX010101000','taller@local',X'00','application/octet-stream',UTC_TIMESTAMP(6));
INSERT IGNORE INTO users(full_name,email,password_hash,role,created_at) VALUES
('Administrador','admin@tallernorte.local','$2a$12$knAoE2BBRN8.Y0TauVeWdOfZ60nI/tJPEDEk19LJKdDAGEjLJukxi','ADMINISTRADOR',UTC_TIMESTAMP(6)),
('Recepcionista','recepcion@tallernorte.local','$2a$12$/i9xJVl5IGHfIeqnv2k0r.86GG45kHp0lVOyh32yCWFJ/8ziV4kjG','RECEPCIONISTA',UTC_TIMESTAMP(6));
