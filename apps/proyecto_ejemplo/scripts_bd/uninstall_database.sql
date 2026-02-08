-- =============================================
-- Script: uninstall_database.sql
-- Descripción: Desinstalación SIMPLE de la base de datos
-- Autor: Sistema
-- Fecha: 2025-09-07
-- =============================================

-- ⚠️ ADVERTENCIA: Este script ELIMINARÁ toda la base de datos
SELECT '⚠️  ADVERTENCIA: ELIMINANDO BASE DE DATOS TIENDA VIRTUAL' AS mensaje;
SELECT 'Esta acción eliminará TODOS los datos permanentemente' AS advertencia;
SELECT '' AS espacio;

-- =============================================
-- MOSTRAR QUÉ SE VA A ELIMINAR
-- =============================================

SELECT 'DATOS QUE SE ELIMINARÁN:' AS info;

-- Mostrar datos actuales si existen
SELECT CONCAT('📊 Vendedores: ', COALESCE((SELECT COUNT(*) FROM tienda_online.sellers), 0)) AS datos;
SELECT CONCAT('📦 Productos: ', COALESCE((SELECT COUNT(*) FROM tienda_online.products), 0)) AS datos;
SELECT CONCAT('📋 Registros auditoría: ', 
    COALESCE((SELECT COUNT(*) FROM tienda_online.sellers_audit), 0) + 
    COALESCE((SELECT COUNT(*) FROM tienda_online.products_audit), 0)
) AS datos;

SELECT '' AS espacio;

-- =============================================
-- PASO 1: ELIMINAR TRIGGERS
-- =============================================

SELECT 'PASO 1/4: Eliminando triggers...' AS paso;

USE tienda_online;

-- Eliminar triggers de productos
DROP TRIGGER IF EXISTS tr_products_after_insert;
DROP TRIGGER IF EXISTS tr_products_after_update;
DROP TRIGGER IF EXISTS tr_products_before_delete;
DROP TRIGGER IF EXISTS tr_products_before_insert;
DROP TRIGGER IF EXISTS tr_products_before_update;

-- Eliminar triggers de vendedores
DROP TRIGGER IF EXISTS tr_sellers_after_insert;
DROP TRIGGER IF EXISTS tr_sellers_after_update;
DROP TRIGGER IF EXISTS tr_sellers_before_delete;
DROP TRIGGER IF EXISTS tr_sellers_before_insert;
DROP TRIGGER IF EXISTS tr_sellers_before_update;

SELECT '✅ Triggers eliminados' AS resultado;

-- =============================================
-- PASO 2: ELIMINAR VISTAS
-- =============================================

SELECT 'PASO 2/4: Eliminando vistas...' AS paso;

DROP VIEW IF EXISTS v_top_sellers_by_inventory_value;
DROP VIEW IF EXISTS v_products_by_price_range;
DROP VIEW IF EXISTS v_inventory_summary;
DROP VIEW IF EXISTS v_seller_statistics;
DROP VIEW IF EXISTS v_products_available;
DROP VIEW IF EXISTS v_products_with_seller;

SELECT '✅ Vistas eliminadas' AS resultado;

-- =============================================
-- PASO 3: ELIMINAR USUARIOS
-- =============================================

SELECT 'PASO 3/4: Eliminando usuarios...' AS paso;

USE mysql;

DROP USER IF EXISTS 'rafarxs'@'localhost';
DROP USER IF EXISTS 'rafarxs'@'%';
DROP USER IF EXISTS 'tienda_readonly'@'localhost';

FLUSH PRIVILEGES;

SELECT '✅ Usuarios eliminados' AS resultado;

-- =============================================
-- PASO 4: ELIMINAR BASE DE DATOS COMPLETA
-- =============================================

SELECT 'PASO 4/4: Eliminando base de datos...' AS paso;

DROP DATABASE IF EXISTS tienda_online;

SELECT '✅ Base de datos eliminada completamente' AS resultado;

-- =============================================
-- VERIFICACIÓN FINAL
-- =============================================

SELECT '' AS espacio;
SELECT '🗑️  ¡DESINSTALACIÓN COMPLETADA!' AS mensaje;
SELECT '' AS espacio;

-- Verificar que todo fue eliminado
SELECT 'VERIFICACIÓN:' AS info;
SELECT CASE 
    WHEN COUNT(*) = 0 THEN '✅ Base de datos eliminada correctamente'
    ELSE '⚠️  La base de datos aún existe'
END AS estado
FROM INFORMATION_SCHEMA.SCHEMATA 
WHERE SCHEMA_NAME = 'tienda_online';

SELECT CASE 
    WHEN COUNT(*) = 0 THEN '✅ Usuarios eliminados correctamente'
    ELSE CONCAT('⚠️  Aún existen ', COUNT(*), ' usuarios')
END AS usuarios
FROM mysql.user 
WHERE User LIKE 'rafarxs%' OR User = 'tienda_readonly';

SELECT '' AS espacio;
SELECT 'ELEMENTOS ELIMINADOS:' AS resumen;
SELECT '🗑️  Base de datos: tienda_online' AS eliminado;
SELECT '🗑️  Tablas: sellers, products, audit tables' AS eliminado;
SELECT '🗑️  Vistas: 6 vistas de consulta' AS eliminado;
SELECT '🗑️  Triggers: sistema de auditoría completo' AS eliminado;
SELECT '🗑️  Usuarios: rafarxs, tienda_readonly' AS eliminado;
SELECT '🗑️  Datos: toda la información almacenada' AS eliminado;

SELECT '' AS espacio;
SELECT '💡 Para reinstalar, ejecuta: install_database.sql' AS consejo;
SELECT '🔄 Sistema completamente limpio y listo para nueva instalación' AS final;