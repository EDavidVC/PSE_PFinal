-- Migración: tabla de configuración general de tiempos de sesión
USE tienda_db;

CREATE TABLE IF NOT EXISTS configuracion (
    clave          VARCHAR(50)   NOT NULL PRIMARY KEY,
    valor          INT           NOT NULL,
    descripcion    VARCHAR(100)  NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

INSERT IGNORE INTO configuracion (clave, valor, descripcion) VALUES
    ('tiempo_limite_inactividad_default', 10, 'Minutos de inactividad por defecto para nuevos usuarios'),
    ('tiempo_total_sesion_default', 10, 'Tiempo total de sesión por defecto para nuevos usuarios');

SELECT 'Configuración de sesiones inicializada' AS resultado;
