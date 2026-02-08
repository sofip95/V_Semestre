-- =============================================
-- Script: 1_create_users.sql
-- Descripción: Creación de usuarios para la base de datos Tienda Virtual
-- Autor: Sistema
-- Fecha: 2025-09-07
-- =============================================

-- Usar la base de datos
USE tienda_online;

-- =============================================
-- USUARIO PARA APLICACIÓN
-- =============================================

-- Eliminar usuario si existe
DROP USER IF EXISTS 'rafarxs'@'localhost';
DROP USER IF EXISTS 'rafarxs'@'%';

-- Crear usuario para la aplicación (local)
CREATE USER 'rafarxs'@'localhost' 
IDENTIFIED BY '123456'
COMMENT 'Usuario principal para aplicación Tienda Virtual';

-- Crear usuario para la aplicación (remoto)
CREATE USER 'rafarxs'@'%' 
IDENTIFIED BY '123456'
COMMENT 'Usuario principal para aplicación Tienda Virtual (acceso remoto)';

-- =============================================
-- PERMISOS PARA USUARIO DE APLICACIÓN
-- =============================================

-- Otorgar permisos completos en la base de datos tienda_online
GRANT SELECT, INSERT, UPDATE, DELETE, EXECUTE 
ON tienda_online.* 
TO 'rafarxs'@'localhost';

GRANT SELECT, INSERT, UPDATE, DELETE, EXECUTE 
ON tienda_online.* 
TO 'rafarxs'@'%';

-- =============================================
-- USUARIO SOLO LECTURA (PARA REPORTES)
-- =============================================

-- Eliminar usuario si existe
DROP USER IF EXISTS 'tienda_readonly'@'localhost';

-- Crear usuario de solo lectura
CREATE USER 'tienda_readonly'@'localhost' 
IDENTIFIED BY 'readonly123'
COMMENT 'Usuario de solo lectura para reportes y consultas';

-- Otorgar solo permisos de lectura
GRANT SELECT 
ON tienda_online.* 
TO 'tienda_readonly'@'localhost';

-- =============================================
-- APLICAR CAMBIOS
-- =============================================

-- Aplicar todos los cambios de permisos
FLUSH PRIVILEGES;

-- Mostrar confirmación
SELECT 'Usuarios creados exitosamente:' AS resultado
UNION ALL
SELECT '- rafarxs (aplicación)'
UNION ALL
SELECT '- tienda_readonly (solo lectura)';