-- Recepción de vehículos, traspaso interno y auditoría de órdenes.
ALTER TABLE users ADD COLUMN IF NOT EXISTS taller_id BIGINT NULL;

UPDATE users
SET taller_id = (SELECT id FROM talleres WHERE deleted_at IS NULL ORDER BY id LIMIT 1)
WHERE taller_id IS NULL;

INSERT INTO users(full_name,email,password_hash,role,taller_id,created_at)
SELECT 'Mecánico de prueba','mecanico.ordenes@tallernorte.local',
       '$2a$12$MyyvdenZe0T3Uq/6Pud6deVLGlKfDWr5/BC4vOx67ikzoOacdoZFe','MECANICO',
       (SELECT id FROM talleres WHERE deleted_at IS NULL ORDER BY id LIMIT 1),UTC_TIMESTAMP(6)
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email='mecanico.ordenes@tallernorte.local' AND deleted_at IS NULL);

INSERT INTO users(full_name,email,password_hash,role,taller_id,created_at)
SELECT 'Asesor de prueba','asesor.ordenes@tallernorte.local',
       '$2a$12$ewULX/hmEx2BE/g8C9a8T.qq3bXtk8bvPQ1tF0.2fMljVPbToaM9C','ASESOR_SERVICIO',
       (SELECT id FROM talleres WHERE deleted_at IS NULL ORDER BY id LIMIT 1),UTC_TIMESTAMP(6)
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email='asesor.ordenes@tallernorte.local' AND deleted_at IS NULL);

SET @users_taller_fk = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE users ADD CONSTRAINT fk_users_taller FOREIGN KEY (taller_id) REFERENCES talleres(id)',
        'SELECT 1')
    FROM information_schema.TABLE_CONSTRAINTS
    WHERE CONSTRAINT_SCHEMA = DATABASE() AND TABLE_NAME = 'users'
      AND CONSTRAINT_NAME = 'fk_users_taller'
);
PREPARE users_taller_fk_statement FROM @users_taller_fk;
EXECUTE users_taller_fk_statement;
DEALLOCATE PREPARE users_taller_fk_statement;

CREATE INDEX IF NOT EXISTS idx_users_taller_rol ON users(taller_id, role, deleted_at);

CREATE TABLE IF NOT EXISTS ordenes_reparacion (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    folio VARCHAR(32) NOT NULL,
    taller_id BIGINT NOT NULL,
    cliente_id BIGINT NOT NULL,
    vehiculo_id BIGINT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    kilometraje_ingreso BIGINT NOT NULL,
    nivel_combustible VARCHAR(20) NOT NULL,
    motivo_ingreso VARCHAR(1000) NOT NULL,
    condiciones_ingreso VARCHAR(2000) NOT NULL,
    evidencia LONGBLOB NULL,
    evidencia_tipo VARCHAR(100) NULL,
    abierto_por BIGINT NOT NULL,
    responsable_id BIGINT NULL,
    entregado_diagnostico_por BIGINT NULL,
    entregado_diagnostico_at DATETIME(6) NULL,
    cancelado_por BIGINT NULL,
    cancelado_at DATETIME(6) NULL,
    motivo_cancelacion VARCHAR(500) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    deleted_at DATETIME(6) NULL,
    deleted_by BIGINT NULL,
    UNIQUE KEY uk_ordenes_folio(folio),
    INDEX idx_ordenes_taller_fecha(taller_id, deleted_at, created_at, id),
    INDEX idx_ordenes_taller_estado_fecha(taller_id, estado, deleted_at, created_at),
    INDEX idx_ordenes_vehiculo(vehiculo_id, deleted_at, created_at),
    INDEX idx_ordenes_responsable(responsable_id, estado, deleted_at),
    CONSTRAINT fk_ordenes_taller FOREIGN KEY (taller_id) REFERENCES talleres(id),
    CONSTRAINT fk_ordenes_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id),
    CONSTRAINT fk_ordenes_vehiculo FOREIGN KEY (vehiculo_id) REFERENCES vehiculos(id),
    CONSTRAINT fk_ordenes_abierto_por FOREIGN KEY (abierto_por) REFERENCES users(id),
    CONSTRAINT fk_ordenes_responsable FOREIGN KEY (responsable_id) REFERENCES users(id),
    CONSTRAINT fk_ordenes_entregado_por FOREIGN KEY (entregado_diagnostico_por) REFERENCES users(id),
    CONSTRAINT fk_ordenes_cancelado_por FOREIGN KEY (cancelado_por) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS ordenes_auditoria (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    orden_id BIGINT NOT NULL,
    accion VARCHAR(40) NOT NULL,
    detalle VARCHAR(2000) NOT NULL,
    usuario_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    INDEX idx_ordenes_auditoria_orden(orden_id, created_at),
    CONSTRAINT fk_ordenes_auditoria_orden FOREIGN KEY (orden_id) REFERENCES ordenes_reparacion(id),
    CONSTRAINT fk_ordenes_auditoria_usuario FOREIGN KEY (usuario_id) REFERENCES users(id)
);

-- Completa instalaciones existentes donde Hibernate haya creado primero las tablas básicas.
CREATE UNIQUE INDEX IF NOT EXISTS uk_ordenes_folio ON ordenes_reparacion(folio);
CREATE INDEX IF NOT EXISTS idx_ordenes_taller_estado_fecha
    ON ordenes_reparacion(taller_id, estado, deleted_at, created_at);
CREATE INDEX IF NOT EXISTS idx_ordenes_taller_fecha
    ON ordenes_reparacion(taller_id, deleted_at, created_at, id);
CREATE INDEX IF NOT EXISTS idx_ordenes_vehiculo
    ON ordenes_reparacion(vehiculo_id, deleted_at, created_at);
CREATE INDEX IF NOT EXISTS idx_ordenes_responsable
    ON ordenes_reparacion(responsable_id, estado, deleted_at);
CREATE INDEX IF NOT EXISTS idx_ordenes_auditoria_orden
    ON ordenes_auditoria(orden_id, created_at);
