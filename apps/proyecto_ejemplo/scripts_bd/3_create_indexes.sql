-- =============================================
-- Script: 3_create_indexes.sql
-- Descripción: Creación de índices para optimización de consultas
-- Autor: Sistema
-- Fecha: 2025-09-07
-- =============================================

-- Usar la base de datos
USE tienda_online;

-- =============================================
-- ÍNDICES PARA TABLA sellers
-- =============================================

-- Índice para búsquedas por email (ya es UNIQUE, pero explícito para claridad)
-- El índice UNIQUE ya existe, no necesitamos crearlo nuevamente

-- Índice para búsquedas por nombre (consultas frecuentes)
CREATE INDEX idx_sellers_name 
ON sellers(name)
COMMENT 'Índice para búsquedas rápidas por nombre de vendedor';

-- Índice para búsquedas por teléfono
CREATE INDEX idx_sellers_phone 
ON sellers(phone)
COMMENT 'Índice para búsquedas por número de teléfono';

-- Índice para ordenamiento por fecha de creación
CREATE INDEX idx_sellers_created_at 
ON sellers(created_at)
COMMENT 'Índice para ordenamiento por fecha de registro';

-- =============================================
-- ÍNDICES PARA TABLA products
-- =============================================

-- Índice para búsquedas por seller_id (consultas muy frecuentes)
-- La clave foránea ya crea un índice automáticamente en la mayoría de motores
CREATE INDEX idx_products_seller_id 
ON products(seller_id)
COMMENT 'Índice para búsquedas de productos por vendedor';

-- Índice para búsquedas por nombre de producto
CREATE INDEX idx_products_name 
ON products(name)
COMMENT 'Índice para búsquedas rápidas por nombre de producto';

-- Índice para filtros por rango de precios
CREATE INDEX idx_products_price 
ON products(price)
COMMENT 'Índice para filtros y ordenamiento por precio';

-- Índice para filtros por stock disponible
CREATE INDEX idx_products_stock 
ON products(stock)
COMMENT 'Índice para consultas de productos con stock';

-- Índice para ordenamiento por fecha de creación
CREATE INDEX idx_products_created_at 
ON products(created_at)
COMMENT 'Índice para ordenamiento por fecha de creación';

-- =============================================
-- ÍNDICES COMPUESTOS (Consultas específicas)
-- =============================================

-- Índice compuesto para búsquedas de productos con stock de un vendedor específico
CREATE INDEX idx_products_seller_stock 
ON products(seller_id, stock)
COMMENT 'Índice compuesto para productos con stock por vendedor';

-- Índice compuesto para búsquedas de productos por vendedor y precio
CREATE INDEX idx_products_seller_price 
ON products(seller_id, price)
COMMENT 'Índice compuesto para productos por vendedor ordenados por precio';

-- Índice compuesto para productos activos (con stock) ordenados por precio
CREATE INDEX idx_products_stock_price 
ON products(stock, price)
COMMENT 'Índice compuesto para productos disponibles ordenados por precio';

-- =============================================
-- ÍNDICES PARA TEXTO (Búsquedas de texto)
-- =============================================

-- Índice de texto completo para búsquedas en nombre y descripción de productos
-- Nota: FULLTEXT funciona mejor con MyISAM, pero InnoDB también lo soporta desde MySQL 5.6
CREATE FULLTEXT INDEX idx_products_search 
ON products(name, description)
COMMENT 'Índice de texto completo para búsquedas en nombre y descripción';

-- =============================================
-- VERIFICACIÓN DE ÍNDICES CREADOS
-- =============================================

-- Mostrar índices de la tabla sellers
SELECT 'Índices de tabla sellers:' AS informacion;
SHOW INDEX FROM sellers;

-- Mostrar índices de la tabla products
SELECT 'Índices de tabla products:' AS informacion;
SHOW INDEX FROM products;

-- =============================================
-- ESTADÍSTICAS DE ÍNDICES
-- =============================================

-- Análizar tablas para optimizar estadísticas de índices
ANALYZE TABLE sellers;
ANALYZE TABLE products;

-- Mensaje de confirmación
SELECT 'Índices creados exitosamente:' AS resultado
UNION ALL
SELECT '✓ Índices básicos por columnas individuales'
UNION ALL
SELECT '✓ Índices compuestos para consultas específicas'
UNION ALL
SELECT '✓ Índice de texto completo para búsquedas'
UNION ALL
SELECT '✓ Estadísticas de índices actualizadas';