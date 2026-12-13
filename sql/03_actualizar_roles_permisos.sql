USE tienda_db;

CREATE TABLE IF NOT EXISTS rol (
    nombre      VARCHAR(20)  NOT NULL,
    descripcion VARCHAR(100) NOT NULL,
    activo      TINYINT(1)   NOT NULL DEFAULT 1,
    PRIMARY KEY (nombre)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS modulo (
    codigo      VARCHAR(20)  NOT NULL,
    nombre      VARCHAR(50)  NOT NULL,
    descripcion VARCHAR(120) NULL,
    PRIMARY KEY (codigo)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS rol_modulo (
    rol_nombre    VARCHAR(20) NOT NULL,
    modulo_codigo VARCHAR(20) NOT NULL,
    PRIMARY KEY (rol_nombre, modulo_codigo),
    CONSTRAINT fk_rm_rol FOREIGN KEY (rol_nombre) REFERENCES rol (nombre),
    CONSTRAINT fk_rm_modulo FOREIGN KEY (modulo_codigo) REFERENCES modulo (codigo)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

INSERT INTO rol (nombre, descripcion, activo) VALUES
    ('ADMIN',  'Administrador: acceso total', 1),
    ('CAJERO', 'Cajero: ventas y clientes', 1)
ON DUPLICATE KEY UPDATE descripcion = VALUES(descripcion), activo = 1;

INSERT INTO modulo (codigo, nombre, descripcion) VALUES
    ('INICIO',     'Inicio',     'Panel de acciones según el rol'),
    ('VENTAS',     'Ventas',     'Carrito, cobro y control de stock'),
    ('CLIENTES',   'Clientes',   'Alta, consulta y mantenimiento'),
    ('CATEGORIAS', 'Categorías', 'Alta, consulta y baja lógica'),
    ('PRODUCTOS',  'Productos',  'Catálogo, precios y stock'),
    ('BOLETA',     'Boleta',     'Consulta e impresión de boletas'),
    ('USUARIOS',   'Usuarios',   'Alta de cajeros/admins y permisos')
ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), descripcion = VALUES(descripcion);

INSERT IGNORE INTO rol_modulo (rol_nombre, modulo_codigo) VALUES
    ('ADMIN', 'INICIO'), ('ADMIN', 'VENTAS'), ('ADMIN', 'CLIENTES'),
    ('ADMIN', 'CATEGORIAS'), ('ADMIN', 'PRODUCTOS'), ('ADMIN', 'BOLETA'),
    ('ADMIN', 'USUARIOS'),
    ('CAJERO', 'INICIO'), ('CAJERO', 'VENTAS'), ('CAJERO', 'CLIENTES');

SELECT r.nombre AS rol, GROUP_CONCAT(rm.modulo_codigo ORDER BY rm.modulo_codigo) AS modulos
FROM rol r LEFT JOIN rol_modulo rm ON rm.rol_nombre = r.nombre
GROUP BY r.nombre;
