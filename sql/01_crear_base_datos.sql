CREATE DATABASE IF NOT EXISTS tienda_db
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE tienda_db;

CREATE USER IF NOT EXISTS 'davidvelz'@'localhost' IDENTIFIED BY 'hellmepo';
ALTER USER 'davidvelz'@'localhost' IDENTIFIED BY 'hellmepo';
GRANT SELECT, INSERT, UPDATE, DELETE ON tienda_db.* TO 'davidvelz'@'localhost';
FLUSH PRIVILEGES;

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

CREATE TABLE IF NOT EXISTS usuario (
    id_usuario        INT          NOT NULL AUTO_INCREMENT,
    username          VARCHAR(30)  NOT NULL,
    password_hash     CHAR(64)     NOT NULL,
    nombre            VARCHAR(100) NOT NULL,
    rol               ENUM('ADMIN', 'CAJERO') NOT NULL,
    activo            TINYINT(1)   NOT NULL DEFAULT 1,
    intentos_fallidos INT          NOT NULL DEFAULT 0,
    bloqueado         TINYINT(1)   NOT NULL DEFAULT 0,
    tiempo_limite_inactividad INT  NOT NULL DEFAULT 10 COMMENT 'Minutos de inactividad permitidos antes de cerrar sesión (default 10)',
    tiempo_total_sesion   INT      NOT NULL DEFAULT 10 COMMENT 'Minutos totales de sesión antes de requerir nuevo login (default 10)',
    fecha_inicio_sesion   DATETIME NULL COMMENT 'Fecha y hora en que inició la sesión actual',
    fecha_ultima_actividad DATETIME NULL COMMENT 'Fecha y hora de la última acción del usuario',
    PRIMARY KEY (id_usuario),
    UNIQUE KEY uq_usuario_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS categoria (
    id_categoria INT          NOT NULL AUTO_INCREMENT,
    nombre       VARCHAR(50)  NOT NULL,
    activo       TINYINT(1)   NOT NULL DEFAULT 1,
    PRIMARY KEY (id_categoria),
    UNIQUE KEY uq_categoria_nombre (nombre)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS cliente (
    id_cliente INT          NOT NULL AUTO_INCREMENT,
    nombre     VARCHAR(100) NOT NULL,
    ruc_dni    VARCHAR(20)  NULL,
    telefono   VARCHAR(20)  NULL,
    email      VARCHAR(100) NULL,
    activo     TINYINT(1)   NOT NULL DEFAULT 1,
    PRIMARY KEY (id_cliente)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS producto (
    id_producto   INT           NOT NULL AUTO_INCREMENT,
    codigo_barras VARCHAR(30)   NOT NULL,
    nombre        VARCHAR(100)  NOT NULL,
    id_categoria  INT           NOT NULL,
    precio        DECIMAL(10,2) NOT NULL,
    stock         INT           NOT NULL DEFAULT 0,
    activo        TINYINT(1)    NOT NULL DEFAULT 1,
    PRIMARY KEY (id_producto),
    UNIQUE KEY uq_producto_codigo (codigo_barras),
    CONSTRAINT fk_producto_categoria FOREIGN KEY (id_categoria) REFERENCES categoria (id_categoria),
    CONSTRAINT ck_producto_precio CHECK (precio > 0),
    CONSTRAINT ck_producto_stock  CHECK (stock >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS venta (
    id_venta   INT           NOT NULL AUTO_INCREMENT,
    id_cliente INT           NOT NULL,
    id_usuario INT           NOT NULL,
    fecha      DATETIME      NOT NULL,
    subtotal   DECIMAL(10,2) NOT NULL,
    igv        DECIMAL(10,2) NOT NULL,
    total      DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id_venta),
    CONSTRAINT fk_venta_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id_cliente),
    CONSTRAINT fk_venta_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS detalle_venta (
    id_detalle      INT           NOT NULL AUTO_INCREMENT,
    id_venta        INT           NOT NULL,
    id_producto     INT           NOT NULL,
    cantidad        INT           NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    importe         DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id_detalle),
    CONSTRAINT fk_detalle_venta FOREIGN KEY (id_venta) REFERENCES venta (id_venta),
    CONSTRAINT fk_detalle_producto FOREIGN KEY (id_producto) REFERENCES producto (id_producto),
    CONSTRAINT ck_detalle_cantidad CHECK (cantidad > 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS boleta (
    id_boleta  INT           NOT NULL AUTO_INCREMENT,
    id_venta   INT           NOT NULL,
    numero     VARCHAR(20)   NOT NULL,
    fecha      DATETIME      NOT NULL,
    id_cliente INT           NOT NULL,
    id_usuario INT           NOT NULL,
    subtotal   DECIMAL(10,2) NOT NULL,
    igv        DECIMAL(10,2) NOT NULL,
    total      DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id_boleta),
    UNIQUE KEY uq_boleta_numero (numero),
    UNIQUE KEY uq_boleta_venta (id_venta),
    CONSTRAINT fk_boleta_venta FOREIGN KEY (id_venta) REFERENCES venta (id_venta),
    CONSTRAINT fk_boleta_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id_cliente),
    CONSTRAINT fk_boleta_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

INSERT INTO rol (nombre, descripcion, activo) VALUES
    ('ADMIN',  'Administrador: acceso total', 1),
    ('CAJERO', 'Cajero: ventas y clientes', 1)
ON DUPLICATE KEY UPDATE descripcion = VALUES(descripcion), activo = 1;

INSERT INTO modulo (codigo, nombre, descripcion) VALUES
    ('INICIO',      'Inicio',      'Panel de acciones según el rol'),
    ('VENTAS',      'Ventas',      'Carrito, cobro y control de stock'),
    ('CLIENTES',    'Clientes',    'Alta, consulta y mantenimiento'),
    ('CATEGORIAS',  'Categorías',  'Alta, consulta y baja lógica'),
    ('PRODUCTOS',   'Productos',   'Catálogo, precios y stock'),
    ('BOLETA',      'Boleta',      'Consulta e impresión de boletas'),
    ('USUARIOS',    'Usuarios',    'Alta de cajeros/admins y permisos')
ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), descripcion = VALUES(descripcion);

INSERT IGNORE INTO rol_modulo (rol_nombre, modulo_codigo) VALUES
    ('ADMIN', 'INICIO'), ('ADMIN', 'VENTAS'), ('ADMIN', 'CLIENTES'),
    ('ADMIN', 'CATEGORIAS'), ('ADMIN', 'PRODUCTOS'), ('ADMIN', 'BOLETA'),
    ('ADMIN', 'USUARIOS'),
    ('CAJERO', 'INICIO'), ('CAJERO', 'VENTAS'), ('CAJERO', 'CLIENTES');

INSERT INTO usuario (username, password_hash, nombre, rol, activo, intentos_fallidos, bloqueado)
VALUES
    ('admin',  '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Administrador', 'ADMIN', 1, 0, 0),
    ('cajero', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Cajero',       'CAJERO', 1, 0, 0)
ON DUPLICATE KEY UPDATE
    password_hash = VALUES(password_hash),
    nombre = VALUES(nombre),
    rol = VALUES(rol),
    activo = 1,
    intentos_fallidos = 0,
    bloqueado = 0;

INSERT INTO categoria (id_categoria, nombre, activo) VALUES
    (1, 'Abarrotes', 1), (2, 'Bebidas', 1), (3, 'Lácteos', 1), (4, 'Limpieza', 1)
ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), activo = 1;

INSERT INTO cliente (id_cliente, nombre, ruc_dni, telefono, email, activo) VALUES
    (1, 'Público en general', NULL, NULL, NULL, 1)
ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), activo = 1;

INSERT INTO cliente (nombre, ruc_dni, telefono, email, activo)
SELECT 'Cliente Ejemplo', '20456789012', '999123456', 'cliente@ejemplo.com', 1
WHERE NOT EXISTS (SELECT 1 FROM cliente WHERE nombre = 'Cliente Ejemplo');

INSERT INTO producto (codigo_barras, nombre, id_categoria, precio, stock, activo) VALUES
    ('P001', 'Arroz 1 kg',     1,  4.50, 30, 1),
    ('P002', 'Fideos 500 g',   1,  2.80, 25, 1),
    ('P003', 'Gaseosa 1.5 L',  2,  6.00, 20, 1),
    ('P004', 'Leche 1 L',      3,  5.20, 15, 1),
    ('P005', 'Detergente 1 kg',4, 12.00, 10, 1)
ON DUPLICATE KEY UPDATE
    nombre = VALUES(nombre), id_categoria = VALUES(id_categoria),
    precio = VALUES(precio), stock = VALUES(stock), activo = 1;

SELECT 'rol' AS tabla, COUNT(*) AS filas FROM rol
UNION ALL SELECT 'modulo', COUNT(*) FROM modulo
UNION ALL SELECT 'rol_modulo', COUNT(*) FROM rol_modulo
UNION ALL SELECT 'usuario', COUNT(*) FROM usuario;
