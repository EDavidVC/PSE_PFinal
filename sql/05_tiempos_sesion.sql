-- Migración: agregar control de tiempos de sesión a la tabla usuario
USE tienda_db;

-- 1. Agregar columnas si no existen
SET @col_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'usuario'
      AND COLUMN_NAME = 'tiempo_limite_inactividad');

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE usuario ADD COLUMN tiempo_limite_inactividad INT NULL',
    'SELECT ''tiempo_limite_inactividad ya existe'' AS aviso');
PREPARE sentencia FROM @sql;
EXECUTE sentencia;
DEALLOCATE PREPARE sentencia;

SET @col_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'usuario'
      AND COLUMN_NAME = 'tiempo_total_sesion');

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE usuario ADD COLUMN tiempo_total_sesion INT NULL',
    'SELECT ''tiempo_total_sesion ya existe'' AS aviso');
PREPARE sentencia FROM @sql;
EXECUTE sentencia;
DEALLOCATE PREPARE sentencia;

-- 2. Rellenar NULL con valor predeterminado 10 para usuarios existentes
UPDATE usuario
SET tiempo_limite_inactividad = 10,
    tiempo_total_sesion = 10
WHERE tiempo_limite_inactividad IS NULL OR tiempo_total_sesion IS NULL;

-- 3. Convertir a NOT NULL DEFAULT 10
ALTER TABLE usuario
    MODIFY COLUMN tiempo_limite_inactividad INT NOT NULL DEFAULT 10,
    MODIFY COLUMN tiempo_total_sesion INT NOT NULL DEFAULT 10;

-- 4. Agregar columnas de fecha si no existen
SET @col_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'usuario'
      AND COLUMN_NAME = 'fecha_inicio_sesion');

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE usuario ADD COLUMN fecha_inicio_sesion DATETIME NULL',
    'SELECT ''fecha_inicio_sesion ya existe'' AS aviso');
PREPARE sentencia FROM @sql;
EXECUTE sentencia;
DEALLOCATE PREPARE sentencia;

SET @col_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'usuario'
      AND COLUMN_NAME = 'fecha_ultima_actividad');

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE usuario ADD COLUMN fecha_ultima_actividad DATETIME NULL',
    'SELECT ''fecha_ultima_actividad ya existe'' AS aviso');
PREPARE sentencia FROM @sql;
EXECUTE sentencia;
DEALLOCATE PREPARE sentencia;

SELECT 'Migración de tiempos de sesión completada (default 10 min)' AS resultado;
