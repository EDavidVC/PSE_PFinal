USE tienda_db;

SET @col_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'usuario'
      AND COLUMN_NAME = 'turno');

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE usuario ADD COLUMN turno VARCHAR(20) NOT NULL DEFAULT ''SIN_TURNO''',
    'SELECT ''turno ya existe'' AS aviso');
PREPARE sentencia FROM @sql;
EXECUTE sentencia;
DEALLOCATE PREPARE sentencia;

SET @col_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'usuario'
      AND COLUMN_NAME = 'turno_inicio');

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE usuario ADD COLUMN turno_inicio TIME NULL',
    'SELECT ''turno_inicio ya existe'' AS aviso');
PREPARE sentencia FROM @sql;
EXECUTE sentencia;
DEALLOCATE PREPARE sentencia;

SET @col_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'usuario'
      AND COLUMN_NAME = 'turno_fin');

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE usuario ADD COLUMN turno_fin TIME NULL',
    'SELECT ''turno_fin ya existe'' AS aviso');
PREPARE sentencia FROM @sql;
EXECUTE sentencia;
DEALLOCATE PREPARE sentencia;

UPDATE usuario
SET turno = 'SIN_TURNO'
WHERE turno IS NULL
   OR turno NOT IN ('MANANA', 'TARDE', 'PERSONALIZADO', 'SIN_TURNO');

UPDATE usuario
SET turno_inicio = NULL,
    turno_fin = NULL
WHERE turno IN ('MANANA', 'TARDE', 'SIN_TURNO');

UPDATE usuario
SET turno = 'SIN_TURNO'
WHERE turno = 'PERSONALIZADO'
  AND (turno_inicio IS NULL OR turno_fin IS NULL);

SELECT 'Migración de turnos completada' AS resultado;
