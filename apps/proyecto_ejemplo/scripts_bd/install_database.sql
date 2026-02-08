-- =============================================
-- Script: install_database.sql
-- Descripción: Instalación AUTOMÁTICA ejecutando todos los scripts
-- Autor: Sistema
-- Fecha: 2025-09-07
-- =============================================

SELECT '🚀 INSTALANDO BASE DE DATOS TIENDA VIRTUAL...' AS mensaje;
SELECT 'Ejecutando scripts en secuencia automática...' AS info;
SELECT '' AS espacio;

-- =============================================
-- EJECUTAR SCRIPTS EN ORDEN AUTOMÁTICO
-- =============================================

-- PASO 1: Crear base de datos
SELECT 'PASO 1/7: Ejecutando 0_create_database.sql...' AS paso;
SOURCE 0_create_database.sql;
SELECT '✅ Base de datos creada' AS resultado;

-- PASO 2: Crear usuarios
SELECT 'PASO 2/7: Ejecutando 1_create_users.sql...' AS paso;
SOURCE 1_create_users.sql;
SELECT '✅ Usuarios creados' AS resultado;

-- PASO 3: Crear tablas
SELECT 'PASO 3/7: Ejecutando 2_create_tables.sql...' AS paso;
SOURCE 2_create_tables.sql;
SELECT '✅ Tablas creadas' AS resultado;

-- PASO 4: Crear índices
SELECT 'PASO 4/7: Ejecutando 3_create_indexes.sql...' AS paso;
SOURCE 3_create_indexes.sql;
SELECT '✅ Índices creados' AS resultado;

-- PASO 5: Crear vistas
SELECT 'PASO 5/7: Ejecutando 4_create_views.sql...' AS paso;
SOURCE 4_create_views.sql;
SELECT '✅ Vistas creadas' AS resultado;

-- PASO 6: Crear triggers
SELECT 'PASO 6/7: Ejecutando 5_create_triggers.sql...' AS paso;
SOURCE 5_create_triggers.sql;
SELECT '✅ Triggers creados' AS resultado;

-- PASO 7: Insertar datos iniciales
SELECT 'PASO 7/7: Ejecutando 6_insert_initial_data.sql...' AS paso;
SOURCE 6_insert_initial_data.sql;
SELECT '✅ Datos iniciales insertados' AS resultado;

-- =============================================
-- VERIFICACIÓN FINAL
-- =============================================

SELECT '' AS espacio;
SELECT '🎉 ¡INSTALACIÓN COMPLETADA!' AS mensaje;
SELECT '' AS espacio;

-- Mostrar resumen
SELECT 'RESUMEN DE INSTALACIÓN:' AS info;
SELECT CONCAT('✅ Vendedores: ', COUNT(*)) AS resumen FROM sellers;
SELECT CONCAT('✅ Productos: ', COUNT(*)) AS resumen FROM products;
SELECT CONCAT('✅ Vistas: ', COUNT(*)) AS resumen FROM INFORMATION_SCHEMA.VIEWS WHERE TABLE_SCHEMA = 'tienda_online';
SELECT CONCAT('✅ Triggers: ', COUNT(*)) AS resumen FROM INFORMATION_SCHEMA.TRIGGERS WHERE TRIGGER_SCHEMA = 'tienda_online';

SELECT '' AS espacio;
SELECT '📝 CONFIGURACIÓN PARA APPLICATION.PROPERTIES:' AS config;
SELECT 'spring.datasource.url=jdbc:mysql://localhost:3306/tienda_online' AS config;
SELECT 'spring.datasource.username=rafarxs' AS config;
SELECT 'spring.datasource.password=123456' AS config;
SELECT 'spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver' AS config;
SELECT 'spring.jpa.show-sql=true' AS config;

SELECT '' AS espacio;
SELECT '🚀 ¡Base de datos lista para usar!' AS mensaje;