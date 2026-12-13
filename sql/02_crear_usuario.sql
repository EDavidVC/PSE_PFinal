CREATE DATABASE IF NOT EXISTS tienda_db
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tienda_db;

CREATE USER IF NOT EXISTS 'davidvelz'@'localhost' IDENTIFIED BY 'hellmepo';
ALTER USER 'davidvelz'@'localhost' IDENTIFIED BY 'hellmepo';
GRANT SELECT, INSERT, UPDATE, DELETE ON tienda_db.* TO 'davidvelz'@'localhost';
FLUSH PRIVILEGES;

SELECT 1 AS conexion_ok;
SELECT user, host FROM mysql.user WHERE user = 'davidvelz';
SHOW GRANTS FOR 'davidvelz'@'localhost';
