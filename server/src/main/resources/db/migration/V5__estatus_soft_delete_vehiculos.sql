-- Fase 02: eliminación suave, catálogo de estatus y vehículos.
CREATE TABLE IF NOT EXISTS estatus (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(40) NOT NULL,
  descripcion VARCHAR(255) NOT NULL,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  deleted_at DATETIME(6) NULL,
  deleted_by BIGINT NULL,
  nombre_activo VARCHAR(40) GENERATED ALWAYS AS (CASE WHEN deleted_at IS NULL THEN LOWER(nombre) ELSE NULL END) STORED,
  UNIQUE KEY uk_estatus_nombre_activo(nombre_activo),
  INDEX idx_estatus_lista(deleted_at,nombre)
);

INSERT INTO estatus(nombre,descripcion)
SELECT 'activo','Registro habilitado y disponible para operaciones.' WHERE NOT EXISTS (SELECT 1 FROM estatus WHERE LOWER(nombre)='activo' AND deleted_at IS NULL);
INSERT INTO estatus(nombre,descripcion)
SELECT 'suspendido','Registro temporalmente inhabilitado, conservado para consulta e historial.' WHERE NOT EXISTS (SELECT 1 FROM estatus WHERE LOWER(nombre)='suspendido' AND deleted_at IS NULL);
INSERT INTO estatus(nombre,descripcion)
SELECT 'actualizado','Registro que requiere revisión después de una actualización administrativa.' WHERE NOT EXISTS (SELECT 1 FROM estatus WHERE LOWER(nombre)='actualizado' AND deleted_at IS NULL);
INSERT INTO estatus(nombre,descripcion)
SELECT 'cancelado','Registro cancelado que permanece disponible para trazabilidad.' WHERE NOT EXISTS (SELECT 1 FROM estatus WHERE LOWER(nombre)='cancelado' AND deleted_at IS NULL);

ALTER TABLE users ADD COLUMN IF NOT EXISTS deleted_at DATETIME(6) NULL, ADD COLUMN IF NOT EXISTS deleted_by BIGINT NULL;
ALTER TABLE password_reset_token ADD COLUMN IF NOT EXISTS deleted_at DATETIME(6) NULL, ADD COLUMN IF NOT EXISTS deleted_by BIGINT NULL;
ALTER TABLE codigos_postales ADD COLUMN IF NOT EXISTS deleted_at DATETIME(6) NULL, ADD COLUMN IF NOT EXISTS deleted_by BIGINT NULL;
ALTER TABLE talleres ADD COLUMN IF NOT EXISTS deleted_at DATETIME(6) NULL, ADD COLUMN IF NOT EXISTS deleted_by BIGINT NULL;
ALTER TABLE clientes ADD COLUMN IF NOT EXISTS deleted_at DATETIME(6) NULL, ADD COLUMN IF NOT EXISTS deleted_by BIGINT NULL;
ALTER TABLE clientes ADD COLUMN IF NOT EXISTS updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6);
ALTER TABLE clientes ADD COLUMN IF NOT EXISTS estatus_id BIGINT NULL;
UPDATE clientes SET estatus_id=(SELECT id FROM estatus WHERE nombre=LOWER(clientes.estatus) AND deleted_at IS NULL LIMIT 1) WHERE estatus_id IS NULL;
UPDATE clientes SET estatus_id=(SELECT id FROM estatus WHERE nombre='activo' AND deleted_at IS NULL LIMIT 1) WHERE estatus_id IS NULL;
ALTER TABLE clientes MODIFY estatus_id BIGINT NOT NULL;
ALTER TABLE clientes DROP COLUMN estatus;
ALTER TABLE clientes ADD INDEX idx_clientes_taller_estatus_orden(taller_id,estatus_id,deleted_at,full_name);
ALTER TABLE clientes ADD INDEX idx_clientes_fecha(deleted_at,created_at);
ALTER TABLE clientes ADD CONSTRAINT fk_clientes_estatus FOREIGN KEY(estatus_id) REFERENCES estatus(id);

ALTER TABLE clientes DROP INDEX uk_clientes_email, DROP INDEX uk_clientes_personal_phone;
ALTER TABLE clientes DROP INDEX uk_clientes_work_phone, DROP INDEX uk_clientes_work_email;
ALTER TABLE clientes ADD COLUMN email_activo VARCHAR(254) GENERATED ALWAYS AS (CASE WHEN deleted_at IS NULL THEN LOWER(email) ELSE NULL END) STORED;
ALTER TABLE clientes ADD COLUMN work_email_activo VARCHAR(254) GENERATED ALWAYS AS (CASE WHEN deleted_at IS NULL THEN LOWER(work_email) ELSE NULL END) STORED;
ALTER TABLE clientes ADD COLUMN personal_phone_activo VARCHAR(20) GENERATED ALWAYS AS (CASE WHEN deleted_at IS NULL THEN personal_phone ELSE NULL END) STORED;
ALTER TABLE clientes ADD COLUMN work_phone_activo VARCHAR(20) GENERATED ALWAYS AS (CASE WHEN deleted_at IS NULL THEN work_phone ELSE NULL END) STORED;
ALTER TABLE clientes ADD COLUMN identidad_activa VARCHAR(180) GENERATED ALWAYS AS (CASE WHEN deleted_at IS NULL THEN CONCAT(LOWER(full_name),'|',birth_date) ELSE NULL END) STORED;
ALTER TABLE clientes ADD UNIQUE KEY uk_clientes_email_activo(email_activo), ADD UNIQUE KEY uk_clientes_work_email_activo(work_email_activo);
ALTER TABLE clientes ADD UNIQUE KEY uk_clientes_personal_phone_activo(personal_phone_activo), ADD UNIQUE KEY uk_clientes_work_phone_activo(work_phone_activo);
ALTER TABLE clientes ADD UNIQUE KEY uk_clientes_identidad_activa(identidad_activa);

ALTER TABLE talleres DROP INDEX uk_taller_rfc, DROP INDEX uk_taller_nombre_direccion;
ALTER TABLE talleres ADD COLUMN rfc_activo VARCHAR(13) GENERATED ALWAYS AS (CASE WHEN deleted_at IS NULL THEN UPPER(rfc) ELSE NULL END) STORED;
ALTER TABLE talleres ADD COLUMN taller_activo TINYINT GENERATED ALWAYS AS (CASE WHEN deleted_at IS NULL THEN 1 ELSE NULL END) STORED;
ALTER TABLE talleres ADD UNIQUE KEY uk_taller_rfc_activo(rfc_activo), ADD UNIQUE KEY uk_taller_direccion_activa(nombre,calle,colonia,municipio,estado,cp,taller_activo);

ALTER TABLE users DROP INDEX email;
ALTER TABLE users ADD COLUMN email_activo VARCHAR(254) GENERATED ALWAYS AS (CASE WHEN deleted_at IS NULL THEN LOWER(email) ELSE NULL END) STORED;
ALTER TABLE users ADD UNIQUE KEY uk_users_email_activo(email_activo);

CREATE TABLE IF NOT EXISTS vehiculos (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  cliente_id BIGINT NOT NULL,
  estatus_id BIGINT NOT NULL,
  placa VARCHAR(9) NOT NULL,
  marca VARCHAR(50) NOT NULL,
  modelo VARCHAR(50) NOT NULL,
  numero_serie VARCHAR(17) NOT NULL,
  anio INT NOT NULL,
  version VARCHAR(50) NOT NULL,
  color VARCHAR(50) NOT NULL,
  kilometraje BIGINT NULL,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  deleted_at DATETIME(6) NULL,
  deleted_by BIGINT NULL,
  vin_activo VARCHAR(17) GENERATED ALWAYS AS (CASE WHEN deleted_at IS NULL THEN numero_serie ELSE NULL END) STORED,
  placa_activa VARCHAR(9) GENERATED ALWAYS AS (CASE WHEN deleted_at IS NULL THEN placa ELSE NULL END) STORED,
  UNIQUE KEY uk_vehiculos_vin_activo(vin_activo),
  UNIQUE KEY uk_vehiculos_placa_activa(placa_activa),
  INDEX idx_vehiculos_cliente_orden(cliente_id,deleted_at,created_at),
  INDEX idx_vehiculos_estatus(estatus_id,deleted_at),
  CONSTRAINT fk_vehiculos_cliente FOREIGN KEY(cliente_id) REFERENCES clientes(id),
  CONSTRAINT fk_vehiculos_estatus FOREIGN KEY(estatus_id) REFERENCES estatus(id)
);
