-- =============================================
-- Script: 2_create_tables.sql
-- Descripción: Creación de tablas para Tienda Virtual
-- Autor: Sistema
-- Fecha: 2025-09-07
-- =============================================

-- Usar la base de datos
USE tienda_online;

-- =============================================
-- TABLA: sellers (Vendedores)
-- =============================================

CREATE TABLE sellers (
    -- Clave primaria
    id BIGINT AUTO_INCREMENT PRIMARY KEY 
    COMMENT 'Identificador único del vendedor',
    
    -- Información básica
    name VARCHAR(100) NOT NULL 
    COMMENT 'Nombre completo del vendedor',
    
    email VARCHAR(150) UNIQUE NOT NULL 
    COMMENT 'Correo electrónico único del vendedor',
    
    phone VARCHAR(20) NULL 
    COMMENT 'Número de teléfono del vendedor',
    
    address VARCHAR(255) NULL 
    COMMENT 'Dirección física del vendedor',
    
    -- Campos de auditoría
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP 
    COMMENT 'Fecha y hora de creación del registro',
    
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP 
    COMMENT 'Fecha y hora de última actualización'
    
) ENGINE=InnoDB 
  CHARACTER SET utf8mb4 
  COLLATE utf8mb4_unicode_ci 
  COMMENT='Tabla que almacena información de vendedores';

-- =============================================
-- TABLA: products (Productos)
-- =============================================

CREATE TABLE products (
    -- Clave primaria
    id BIGINT AUTO_INCREMENT PRIMARY KEY 
    COMMENT 'Identificador único del producto',
    
    -- Información del producto
    name VARCHAR(100) NOT NULL 
    COMMENT 'Nombre del producto',
    
    description TEXT NULL 
    COMMENT 'Descripción detallada del producto',
    
    price DECIMAL(10,2) NOT NULL 
    COMMENT 'Precio del producto (hasta 99,999,999.99)',
    
    stock INT NOT NULL DEFAULT 0 
    COMMENT 'Cantidad disponible en inventario',
    
    -- Relación con vendedor
    seller_id BIGINT NOT NULL 
    COMMENT 'Identificador del vendedor que ofrece el producto',
    
    -- Campos de auditoría
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP 
    COMMENT 'Fecha y hora de creación del registro',
    
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP 
    COMMENT 'Fecha y hora de última actualización',
    
    -- Restricciones
    CONSTRAINT fk_product_seller 
        FOREIGN KEY (seller_id) 
        REFERENCES sellers(id) 
        ON DELETE RESTRICT 
        ON UPDATE CASCADE
        COMMENT 'Clave foránea que relaciona producto con vendedor',
    
    -- Validaciones de negocio
    CONSTRAINT chk_price_positive 
        CHECK (price > 0) 
        COMMENT 'El precio debe ser mayor a cero',
    
    CONSTRAINT chk_stock_non_negative 
        CHECK (stock >= 0) 
        COMMENT 'El stock no puede ser negativo'
    
) ENGINE=InnoDB 
  CHARACTER SET utf8mb4 
  COLLATE utf8mb4_unicode_ci 
  COMMENT='Tabla que almacena información de productos';

-- =============================================
-- CONFIRMACIÓN
-- =============================================

-- Mostrar tablas creadas
SHOW TABLES;

-- Mostrar estructura de las tablas
SELECT 'Estructura de tabla sellers:' AS informacion;
DESCRIBE sellers;

SELECT 'Estructura de tabla products:' AS informacion;
DESCRIBE products;

-- Mensaje de confirmación
SELECT 'Tablas creadas exitosamente:' AS resultado
UNION ALL
SELECT '- sellers (vendedores)'
UNION ALL
SELECT '- products (productos)'
UNION ALL
SELECT 'Relaciones establecidas correctamente' AS resultado;