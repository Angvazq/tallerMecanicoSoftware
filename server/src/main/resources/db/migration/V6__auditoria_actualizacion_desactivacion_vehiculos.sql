-- Conserva versiones de la ficha para auditoría sin modificar información histórica de otros módulos.
CREATE TABLE IF NOT EXISTS vehiculo_auditoria (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehiculo_id BIGINT NOT NULL,
    accion VARCHAR(20) NOT NULL,
    datos_anteriores LONGTEXT NOT NULL,
    datos_nuevos LONGTEXT NULL,
    usuario_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    INDEX idx_vehiculo_auditoria_historial(vehiculo_id, created_at),
    INDEX idx_vehiculo_auditoria_usuario(usuario_id, created_at),
    CONSTRAINT fk_vehiculo_auditoria_vehiculo FOREIGN KEY (vehiculo_id) REFERENCES vehiculos(id),
    CONSTRAINT fk_vehiculo_auditoria_usuario FOREIGN KEY (usuario_id) REFERENCES users(id)
);

-- Completa instalaciones existentes donde Hibernate haya creado primero la tabla básica.
ALTER TABLE vehiculo_auditoria
    ADD INDEX IF NOT EXISTS idx_vehiculo_auditoria_historial(vehiculo_id, created_at),
    ADD INDEX IF NOT EXISTS idx_vehiculo_auditoria_usuario(usuario_id, created_at);

SET @audit_user_fk_sql = (
    SELECT IF(
        COUNT(*) = 0,
        'ALTER TABLE vehiculo_auditoria ADD CONSTRAINT fk_vehiculo_auditoria_usuario FOREIGN KEY (usuario_id) REFERENCES users(id)',
        'SELECT 1'
    )
    FROM information_schema.TABLE_CONSTRAINTS
    WHERE CONSTRAINT_SCHEMA = DATABASE()
      AND TABLE_NAME = 'vehiculo_auditoria'
      AND CONSTRAINT_NAME = 'fk_vehiculo_auditoria_usuario'
);
PREPARE audit_user_fk_statement FROM @audit_user_fk_sql;
EXECUTE audit_user_fk_statement;
DEALLOCATE PREPARE audit_user_fk_statement;
