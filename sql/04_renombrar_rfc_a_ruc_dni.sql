USE tienda_db;

SET @tiene_rfc = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'cliente'
      AND COLUMN_NAME = 'rfc');

SET @sql = IF(@tiene_rfc > 0,
    'ALTER TABLE cliente CHANGE COLUMN rfc ruc_dni VARCHAR(20) NULL',
    'SELECT ''El campo ya estaba migrado'' AS aviso');

PREPARE sentencia FROM @sql;
EXECUTE sentencia;
DEALLOCATE PREPARE sentencia;

UPDATE cliente
SET ruc_dni = '20456789012'
WHERE nombre = 'Cliente Ejemplo' AND ruc_dni IN ('XAXX010101000', '');

SHOW COLUMNS FROM cliente LIKE 'ruc_dni';
