USE tienda_db;

CREATE TABLE IF NOT EXISTS cierre_caja (
    id_cierre       INT           NOT NULL AUTO_INCREMENT,
    id_usuario      INT           NOT NULL,
    fecha_cierre    DATETIME      NOT NULL,
    cantidad_ventas INT           NOT NULL DEFAULT 0,
    total_ventas    DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    observacion     VARCHAR(200)  NULL,
    PRIMARY KEY (id_cierre),
    KEY idx_cierre_usuario_fecha (id_usuario, fecha_cierre),
    CONSTRAINT fk_cierre_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

INSERT INTO modulo (codigo, nombre, descripcion) VALUES
    ('CAJA', 'Cierre de caja', 'Cierre de turno e informe de ventas')
ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), descripcion = VALUES(descripcion);

INSERT IGNORE INTO rol_modulo (rol_nombre, modulo_codigo) VALUES
    ('ADMIN', 'CAJA'),
    ('CAJERO', 'CAJA');

SELECT 'Migración de cierre de caja completada' AS resultado;
