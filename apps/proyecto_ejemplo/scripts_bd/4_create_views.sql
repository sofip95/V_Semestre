-- =============================================
-- Script: 4_create_views.sql
-- Descripción: Creación de vistas para consultas frecuentes y reportes
-- Autor: Sistema
-- Fecha: 2025-09-07
-- =============================================

-- Usar la base de datos
USE tienda_online;

-- =============================================
-- VISTA: Productos con información del vendedor
-- =============================================

CREATE OR REPLACE VIEW v_products_with_seller AS
SELECT 
    -- Información del producto
    p.id AS product_id,
    p.name AS product_name,
    p.description AS product_description,
    p.price AS product_price,
    p.stock AS product_stock,
    p.created_at AS product_created_at,
    p.updated_at AS product_updated_at,
    
    -- Información del vendedor
    s.id AS seller_id,
    s.name AS seller_name,
    s.email AS seller_email,
    s.phone AS seller_phone,
    s.address AS seller_address,
    
    -- Campos calculados
    CASE 
        WHEN p.stock > 0 THEN 'Disponible'
        ELSE 'Agotado'
    END AS stock_status,
    
    -- Categorización por precio
    CASE 
        WHEN p.price < 50.00 THEN 'Económico'
        WHEN p.price BETWEEN 50.00 AND 200.00 THEN 'Moderado'
        ELSE 'Premium'
    END AS price_category

FROM products p
INNER JOIN sellers s ON p.seller_id = s.id
COMMENT 'Vista que combina productos con información completa del vendedor';

-- =============================================
-- VISTA: Productos disponibles (con stock)
-- =============================================

CREATE OR REPLACE VIEW v_products_available AS
SELECT 
    p.id,
    p.name,
    p.description,
    p.price,
    p.stock,
    s.name AS seller_name,
    s.email AS seller_email,
    p.created_at
FROM products p
INNER JOIN sellers s ON p.seller_id = s.id
WHERE p.stock > 0
ORDER BY p.created_at DESC
COMMENT 'Vista de productos que tienen stock disponible';

-- =============================================
-- VISTA: Estadísticas por vendedor
-- =============================================

CREATE OR REPLACE VIEW v_seller_statistics AS
SELECT 
    s.id AS seller_id,
    s.name AS seller_name,
    s.email AS seller_email,
    
    -- Contadores
    COUNT(p.id) AS total_products,
    COUNT(CASE WHEN p.stock > 0 THEN 1 END) AS products_with_stock,
    COUNT(CASE WHEN p.stock = 0 THEN 1 END) AS products_out_of_stock,
    
    -- Estadísticas de precio
    COALESCE(MIN(p.price), 0) AS min_price,
    COALESCE(MAX(p.price), 0) AS max_price,
    COALESCE(AVG(p.price), 0) AS avg_price,
    
    -- Estadísticas de stock
    COALESCE(SUM(p.stock), 0) AS total_stock,
    COALESCE(AVG(p.stock), 0) AS avg_stock,
    
    -- Porcentajes
    CASE 
        WHEN COUNT(p.id) > 0 THEN 
            ROUND((COUNT(CASE WHEN p.stock > 0 THEN 1 END) * 100.0 / COUNT(p.id)), 2)
        ELSE 0
    END AS percentage_with_stock,
    
    -- Fechas
    s.created_at AS seller_since,
    MAX(p.created_at) AS last_product_added

FROM sellers s
LEFT JOIN products p ON s.id = p.seller_id
GROUP BY s.id, s.name, s.email, s.created_at
COMMENT 'Vista con estadísticas completas por vendedor';

-- =============================================
-- VISTA: Resumen de inventario
-- =============================================

CREATE OR REPLACE VIEW v_inventory_summary AS
SELECT 
    'Total Productos' AS metric,
    COUNT(*) AS value,
    'unidades' AS unit
FROM products

UNION ALL

SELECT 
    'Productos Disponibles' AS metric,
    COUNT(*) AS value,
    'unidades' AS unit
FROM products 
WHERE stock > 0

UNION ALL

SELECT 
    'Productos Agotados' AS metric,
    COUNT(*) AS value,
    'unidades' AS unit
FROM products 
WHERE stock = 0

UNION ALL

SELECT 
    'Stock Total' AS metric,
    SUM(stock) AS value,
    'unidades' AS unit
FROM products

UNION ALL

SELECT 
    'Valor Total Inventario' AS metric,
    ROUND(SUM(price * stock), 2) AS value,
    'pesos' AS unit
FROM products

UNION ALL

SELECT 
    'Precio Promedio' AS metric,
    ROUND(AVG(price), 2) AS value,
    'pesos' AS unit
FROM products

UNION ALL

SELECT 
    'Total Vendedores' AS metric,
    COUNT(*) AS value,
    'personas' AS unit
FROM sellers

COMMENT 'Vista con resumen ejecutivo del inventario y negocio';

-- =============================================
-- VISTA: Productos por rango de precio
-- =============================================

CREATE OR REPLACE VIEW v_products_by_price_range AS
SELECT 
    price_range,
    COUNT(*) AS total_products,
    AVG(price) AS average_price,
    SUM(stock) AS total_stock,
    COUNT(DISTINCT seller_id) AS unique_sellers
FROM (
    SELECT 
        p.*,
        CASE 
            WHEN price < 50.00 THEN '1. Menos de $50'
            WHEN price BETWEEN 50.00 AND 99.99 THEN '2. $50 - $99'
            WHEN price BETWEEN 100.00 AND 199.99 THEN '3. $100 - $199'
            WHEN price BETWEEN 200.00 AND 499.99 THEN '4. $200 - $499'
            WHEN price BETWEEN 500.00 AND 999.99 THEN '5. $500 - $999'
            ELSE '6. $1000 o más'
        END AS price_range
    FROM products p
) AS categorized_products
GROUP BY price_range
ORDER BY price_range
COMMENT 'Vista que agrupa productos por rangos de precio';

-- =============================================
-- VISTA: Top vendedores por valor de inventario
-- =============================================

CREATE OR REPLACE VIEW v_top_sellers_by_inventory_value AS
SELECT 
    s.id AS seller_id,
    s.name AS seller_name,
    s.email AS seller_email,
    COUNT(p.id) AS total_products,
    SUM(p.stock) AS total_stock,
    ROUND(SUM(p.price * p.stock), 2) AS inventory_value,
    ROUND(AVG(p.price), 2) AS avg_product_price,
    MAX(p.created_at) AS last_product_date
FROM sellers s
INNER JOIN products p ON s.id = p.seller_id
GROUP BY s.id, s.name, s.email
HAVING inventory_value > 0
ORDER BY inventory_value DESC
COMMENT 'Vista de vendedores ordenados por valor total de su inventario';

-- =============================================
-- VERIFICACIÓN DE VISTAS CREADAS
-- =============================================

-- Mostrar todas las vistas creadas
SELECT 'Vistas creadas en la base de datos:' AS informacion;

SELECT 
    TABLE_NAME AS vista_nombre,
    TABLE_COMMENT AS descripcion
FROM INFORMATION_SCHEMA.TABLES 
WHERE TABLE_SCHEMA = 'tienda_online' 
  AND TABLE_TYPE = 'VIEW'
ORDER BY TABLE_NAME;

-- Mensaje de confirmación
SELECT 'Vistas creadas exitosamente:' AS resultado
UNION ALL
SELECT '✓ v_products_with_seller - Productos con info del vendedor'
UNION ALL
SELECT '✓ v_products_available - Solo productos disponibles'
UNION ALL
SELECT '✓ v_seller_statistics - Estadísticas por vendedor'
UNION ALL
SELECT '✓ v_inventory_summary - Resumen ejecutivo'
UNION ALL
SELECT '✓ v_products_by_price_range - Productos por rango de precio'
UNION ALL
SELECT '✓ v_top_sellers_by_inventory_value - Top vendedores por valor';