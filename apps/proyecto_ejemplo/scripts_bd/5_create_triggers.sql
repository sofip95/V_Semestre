-- =============================================
-- Script: 5_create_triggers.sql
-- Descripción: Creación de triggers para auditoría y validaciones
-- Autor: Sistema
-- Fecha: 2025-09-07
-- =============================================

-- Usar la base de datos
USE tienda_online;

-- Cambiar el delimitador para permitir múltiples sentencias en triggers
DELIMITER $$

-- =============================================
-- TABLA DE AUDITORÍA PARA PRODUCTOS
-- =============================================

-- Crear tabla de auditoría para productos
CREATE TABLE IF NOT EXISTS products_audit (
    audit_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    action_type ENUM('INSERT', 'UPDATE', 'DELETE') NOT NULL,
    old_values JSON NULL,
    new_values JSON NULL,
    changed_by VARCHAR(100) DEFAULT USER(),
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ip_address VARCHAR(45) NULL,
    INDEX idx_products_audit_product_id (product_id),
    INDEX idx_products_audit_action_type (action_type),
    INDEX idx_products_audit_changed_at (changed_at)
) ENGINE=InnoDB 
  CHARACTER SET utf8mb4 
  COLLATE utf8mb4_unicode_ci 
  COMMENT='Tabla de auditoría para cambios en productos';

-- =============================================
-- TABLA DE AUDITORÍA PARA VENDEDORES
-- =============================================

-- Crear tabla de auditoría para vendedores
CREATE TABLE IF NOT EXISTS sellers_audit (
    audit_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    seller_id BIGINT NOT NULL,
    action_type ENUM('INSERT', 'UPDATE', 'DELETE') NOT NULL,
    old_values JSON NULL,
    new_values JSON NULL,
    changed_by VARCHAR(100) DEFAULT USER(),
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ip_address VARCHAR(45) NULL,
    INDEX idx_sellers_audit_seller_id (seller_id),
    INDEX idx_sellers_audit_action_type (action_type),
    INDEX idx_sellers_audit_changed_at (changed_at)
) ENGINE=InnoDB 
  CHARACTER SET utf8mb4 
  COLLATE utf8mb4_unicode_ci 
  COMMENT='Tabla de auditoría para cambios en vendedores';

-- =============================================
-- TRIGGERS PARA PRODUCTOS
-- =============================================

-- Trigger AFTER INSERT en productos
CREATE TRIGGER tr_products_after_insert
    AFTER INSERT ON products
    FOR EACH ROW
BEGIN
    -- Registrar la inserción en la tabla de auditoría
    INSERT INTO products_audit (
        product_id, 
        action_type, 
        new_values,
        changed_by,
        changed_at
    ) VALUES (
        NEW.id,
        'INSERT',
        JSON_OBJECT(
            'id', NEW.id,
            'name', NEW.name,
            'description', NEW.description,
            'price', NEW.price,
            'stock', NEW.stock,
            'seller_id', NEW.seller_id,
            'created_at', NEW.created_at
        ),
        USER(),
        NOW()
    );
END$$

-- Trigger AFTER UPDATE en productos
CREATE TRIGGER tr_products_after_update
    AFTER UPDATE ON products
    FOR EACH ROW
BEGIN
    -- Solo registrar si hubo cambios reales
    IF (OLD.name != NEW.name OR 
        OLD.description != NEW.description OR 
        OLD.price != NEW.price OR 
        OLD.stock != NEW.stock OR 
        OLD.seller_id != NEW.seller_id) THEN
        
        INSERT INTO products_audit (
            product_id, 
            action_type, 
            old_values,
            new_values,
            changed_by,
            changed_at
        ) VALUES (
            NEW.id,
            'UPDATE',
            JSON_OBJECT(
                'id', OLD.id,
                'name', OLD.name,
                'description', OLD.description,
                'price', OLD.price,
                'stock', OLD.stock,
                'seller_id', OLD.seller_id,
                'updated_at', OLD.updated_at
            ),
            JSON_OBJECT(
                'id', NEW.id,
                'name', NEW.name,
                'description', NEW.description,
                'price', NEW.price,
                'stock', NEW.stock,
                'seller_id', NEW.seller_id,
                'updated_at', NEW.updated_at
            ),
            USER(),
            NOW()
        );
    END IF;
END$$

-- Trigger BEFORE DELETE en productos
CREATE TRIGGER tr_products_before_delete
    BEFORE DELETE ON products
    FOR EACH ROW
BEGIN
    -- Registrar la eliminación en la tabla de auditoría
    INSERT INTO products_audit (
        product_id, 
        action_type, 
        old_values,
        changed_by,
        changed_at
    ) VALUES (
        OLD.id,
        'DELETE',
        JSON_OBJECT(
            'id', OLD.id,
            'name', OLD.name,
            'description', OLD.description,
            'price', OLD.price,
            'stock', OLD.stock,
            'seller_id', OLD.seller_id,
            'created_at', OLD.created_at,
            'updated_at', OLD.updated_at
        ),
        USER(),
        NOW()
    );
END$

-- =============================================
-- TRIGGERS DE VALIDACIÓN
-- =============================================

-- Trigger para validar datos antes de insertar productos
CREATE TRIGGER tr_products_before_insert
    BEFORE INSERT ON products
    FOR EACH ROW
BEGIN
    -- Validar que el precio sea positivo
    IF NEW.price <= 0 THEN
        SIGNAL SQLSTATE '45000' 
        SET MESSAGE_TEXT = 'El precio del producto debe ser mayor a cero';
    END IF;
    
    -- Validar que el stock no sea negativo
    IF NEW.stock < 0 THEN
        SIGNAL SQLSTATE '45000' 
        SET MESSAGE_TEXT = 'El stock del producto no puede ser negativo';
    END IF;
    
    -- Validar que el nombre no esté vacío
    IF TRIM(NEW.name) = '' THEN
        SIGNAL SQLSTATE '45000' 
        SET MESSAGE_TEXT = 'El nombre del producto no puede estar vacío';
    END IF;
    
    -- Normalizar el nombre (eliminar espacios extra)
    SET NEW.name = TRIM(NEW.name);
    
    -- Si la descripción está vacía, establecerla como NULL
    IF TRIM(COALESCE(NEW.description, '')) = '' THEN
        SET NEW.description = NULL;
    END IF;
END$

-- Trigger para validar datos antes de actualizar productos
CREATE TRIGGER tr_products_before_update
    BEFORE UPDATE ON products
    FOR EACH ROW
BEGIN
    -- Validar que el precio sea positivo
    IF NEW.price <= 0 THEN
        SIGNAL SQLSTATE '45000' 
        SET MESSAGE_TEXT = 'El precio del producto debe ser mayor a cero';
    END IF;
    
    -- Validar que el stock no sea negativo
    IF NEW.stock < 0 THEN
        SIGNAL SQLSTATE '45000' 
        SET MESSAGE_TEXT = 'El stock del producto no puede ser negativo';
    END IF;
    
    -- Validar que el nombre no esté vacío
    IF TRIM(NEW.name) = '' THEN
        SIGNAL SQLSTATE '45000' 
        SET MESSAGE_TEXT = 'El nombre del producto no puede estar vacío';
    END IF;
    
    -- Normalizar el nombre
    SET NEW.name = TRIM(NEW.name);
    
    -- Si la descripción está vacía, establecerla como NULL
    IF TRIM(COALESCE(NEW.description, '')) = '' THEN
        SET NEW.description = NULL;
    END IF;
END$

-- Trigger para validar datos antes de insertar vendedores
CREATE TRIGGER tr_sellers_before_insert
    BEFORE INSERT ON sellers
    FOR EACH ROW
BEGIN
    -- Validar que el nombre no esté vacío
    IF TRIM(NEW.name) = '' THEN
        SIGNAL SQLSTATE '45000' 
        SET MESSAGE_TEXT = 'El nombre del vendedor no puede estar vacío';
    END IF;
    
    -- Validar formato básico del email
    IF NEW.email NOT REGEXP '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}at', OLD.updated_at
        ),
        USER(),
        NOW()
    );
END$$

-- =============================================
-- TRIGGERS PARA VENDEDORES
-- =============================================

-- Trigger AFTER INSERT en vendedores
CREATE TRIGGER tr_sellers_after_insert
    AFTER INSERT ON sellers
    FOR EACH ROW
BEGIN
    INSERT INTO sellers_audit (
        seller_id, 
        action_type, 
        new_values,
        changed_by,
        changed_at
    ) VALUES (
        NEW.id,
        'INSERT',
        JSON_OBJECT(
            'id', NEW.id,
            'name', NEW.name,
            'email', NEW.email,
            'phone', NEW.phone,
            'address', NEW.address,
            'created_at', NEW.created_at
        ),
        USER(),
        NOW()
    );
END$$

-- Trigger AFTER UPDATE en vendedores
CREATE TRIGGER tr_sellers_after_update
    AFTER UPDATE ON sellers
    FOR EACH ROW
BEGIN
    -- Solo registrar si hubo cambios reales
    IF (OLD.name != NEW.name OR 
        OLD.email != NEW.email OR 
        COALESCE(OLD.phone, '') != COALESCE(NEW.phone, '') OR 
        COALESCE(OLD.address, '') != COALESCE(NEW.address, '')) THEN
        
        INSERT INTO sellers_audit (
            seller_id, 
            action_type, 
            old_values,
            new_values,
            changed_by,
            changed_at
        ) VALUES (
            NEW.id,
            'UPDATE',
            JSON_OBJECT(
                'id', OLD.id,
                'name', OLD.name,
                'email', OLD.email,
                'phone', OLD.phone,
                'address', OLD.address,
                'updated_at', OLD.updated_at
            ),
            JSON_OBJECT(
                'id', NEW.id,
                'name', NEW.name,
                'email', NEW.email,
                'phone', NEW.phone,
                'address', NEW.address,
                'updated_at', NEW.updated_at
            ),
            USER(),
            NOW()
        );
    END IF;
END$$

-- Trigger BEFORE DELETE en vendedores
CREATE TRIGGER tr_sellers_before_delete
    BEFORE DELETE ON sellers
    FOR EACH ROW
BEGIN
    -- Verificar si el vendedor tiene productos asociados
    DECLARE product_count INT DEFAULT 0;
    
    SELECT COUNT(*) INTO product_count 
    FROM products 
    WHERE seller_id = OLD.id;
    
    -- Si tiene productos, no permitir la eliminación
    IF product_count > 0 THEN
        SIGNAL SQLSTATE '45000' 
        SET MESSAGE_TEXT = 'No se puede eliminar el vendedor porque tiene productos asociados';
    END IF;
    
    -- Registrar la eliminación en auditoría
    INSERT INTO sellers_audit (
        seller_id, 
        action_type, 
        old_values,
        changed_by,
        changed_at
    ) VALUES (
        OLD.id,
        'DELETE',
        JSON_OBJECT(
            'id', OLD.id,
            'name', OLD.name,
            'email', OLD.email,
            'phone', OLD.phone,
            'address', OLD.address,
            'created_at', OLD.created_at,
            'updated_ THEN
        SIGNAL SQLSTATE '45000' 
        SET MESSAGE_TEXT = 'El formato del email no es válido';
    END IF;
    
    -- Normalizar datos
    SET NEW.name = TRIM(NEW.name);
    SET NEW.email = LOWER(TRIM(NEW.email));
    
    -- Limpiar campos opcionales
    IF TRIM(COALESCE(NEW.phone, '')) = '' THEN
        SET NEW.phone = NULL;
    ELSE
        SET NEW.phone = TRIM(NEW.phone);
    END IF;
    
    IF TRIM(COALESCE(NEW.address, '')) = '' THEN
        SET NEW.address = NULL;
    ELSE
        SET NEW.address = TRIM(NEW.address);
    END IF;
END$

-- Trigger para validar datos antes de actualizar vendedores
CREATE TRIGGER tr_sellers_before_update
    BEFORE UPDATE ON sellers
    FOR EACH ROW
BEGIN
    -- Validar que el nombre no esté vacío
    IF TRIM(NEW.name) = '' THEN
        SIGNAL SQLSTATE '45000' 
        SET MESSAGE_TEXT = 'El nombre del vendedor no puede estar vacío';
    END IF;
    
    -- Validar formato básico del email
    IF NEW.email NOT REGEXP '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}at', OLD.updated_at
        ),
        USER(),
        NOW()
    );
END$$

-- =============================================
-- TRIGGERS PARA VENDEDORES
-- =============================================

-- Trigger AFTER INSERT en vendedores
CREATE TRIGGER tr_sellers_after_insert
    AFTER INSERT ON sellers
    FOR EACH ROW
BEGIN
    INSERT INTO sellers_audit (
        seller_id, 
        action_type, 
        new_values,
        changed_by,
        changed_at
    ) VALUES (
        NEW.id,
        'INSERT',
        JSON_OBJECT(
            'id', NEW.id,
            'name', NEW.name,
            'email', NEW.email,
            'phone', NEW.phone,
            'address', NEW.address,
            'created_at', NEW.created_at
        ),
        USER(),
        NOW()
    );
END$$

-- Trigger AFTER UPDATE en vendedores
CREATE TRIGGER tr_sellers_after_update
    AFTER UPDATE ON sellers
    FOR EACH ROW
BEGIN
    -- Solo registrar si hubo cambios reales
    IF (OLD.name != NEW.name OR 
        OLD.email != NEW.email OR 
        COALESCE(OLD.phone, '') != COALESCE(NEW.phone, '') OR 
        COALESCE(OLD.address, '') != COALESCE(NEW.address, '')) THEN
        
        INSERT INTO sellers_audit (
            seller_id, 
            action_type, 
            old_values,
            new_values,
            changed_by,
            changed_at
        ) VALUES (
            NEW.id,
            'UPDATE',
            JSON_OBJECT(
                'id', OLD.id,
                'name', OLD.name,
                'email', OLD.email,
                'phone', OLD.phone,
                'address', OLD.address,
                'updated_at', OLD.updated_at
            ),
            JSON_OBJECT(
                'id', NEW.id,
                'name', NEW.name,
                'email', NEW.email,
                'phone', NEW.phone,
                'address', NEW.address,
                'updated_at', NEW.updated_at
            ),
            USER(),
            NOW()
        );
    END IF;
END$$

-- Trigger BEFORE DELETE en vendedores
CREATE TRIGGER tr_sellers_before_delete
    BEFORE DELETE ON sellers
    FOR EACH ROW
BEGIN
    -- Verificar si el vendedor tiene productos asociados
    DECLARE product_count INT DEFAULT 0;
    
    SELECT COUNT(*) INTO product_count 
    FROM products 
    WHERE seller_id = OLD.id;
    
    -- Si tiene productos, no permitir la eliminación
    IF product_count > 0 THEN
        SIGNAL SQLSTATE '45000' 
        SET MESSAGE_TEXT = 'No se puede eliminar el vendedor porque tiene productos asociados';
    END IF;
    
    -- Registrar la eliminación en auditoría
    INSERT INTO sellers_audit (
        seller_id, 
        action_type, 
        old_values,
        changed_by,
        changed_at
    ) VALUES (
        OLD.id,
        'DELETE',
        JSON_OBJECT(
            'id', OLD.id,
            'name', OLD.name,
            'email', OLD.email,
            'phone', OLD.phone,
            'address', OLD.address,
            'created_at', OLD.created_at,
            'updated_ THEN
        SIGNAL SQLSTATE '45000' 
        SET MESSAGE_TEXT = 'El formato del email no es válido';
    END IF;
    
    -- Normalizar datos
    SET NEW.name = TRIM(NEW.name);
    SET NEW.email = LOWER(TRIM(NEW.email));
    
    -- Limpiar campos opcionales
    IF TRIM(COALESCE(NEW.phone, '')) = '' THEN
        SET NEW.phone = NULL;
    ELSE
        SET NEW.phone = TRIM(NEW.phone);
    END IF;
    
    IF TRIM(COALESCE(NEW.address, '')) = '' THEN
        SET NEW.address = NULL;
    ELSE
        SET NEW.address = TRIM(NEW.address);
    END IF;
END$

-- Restaurar el delimitador original
DELIMITER ;

-- =============================================
-- VERIFICACIÓN DE TRIGGERS CREADOS
-- =============================================

-- Mostrar todos los triggers creados
SELECT 'Triggers creados en la base de datos:' AS informacion;

SELECT 
    TRIGGER_NAME AS trigger_nombre,
    EVENT_MANIPULATION AS evento,
    EVENT_OBJECT_TABLE AS tabla,
    ACTION_TIMING AS momento
FROM INFORMATION_SCHEMA.TRIGGERS 
WHERE TRIGGER_SCHEMA = 'tienda_online'
ORDER BY EVENT_OBJECT_TABLE, ACTION_TIMING, EVENT_MANIPULATION;

-- Mostrar tablas de auditoría creadas
SELECT 'Tablas de auditoría creadas:' AS informacion;
DESCRIBE products_audit;
DESCRIBE sellers_audit;

-- Mensaje de confirmación
SELECT 'Triggers creados exitosamente:' AS resultado
UNION ALL
SELECT '✓ Triggers de auditoría para productos (INSERT, UPDATE, DELETE)'
UNION ALL
SELECT '✓ Triggers de auditoría para vendedores (INSERT, UPDATE, DELETE)'
UNION ALL
SELECT '✓ Triggers de validación para productos (BEFORE INSERT/UPDATE)'
UNION ALL
SELECT '✓ Triggers de validación para vendedores (BEFORE INSERT/UPDATE)'
UNION ALL
SELECT '✓ Protección contra eliminación de vendedores con productos'
UNION ALL
SELECT '✓ Normalización automática de datos'
UNION ALL
SELECT '✓ Validaciones de formato de email'
UNION ALL
SELECT '✓ Tablas de auditoría con formato JSON';at', OLD.updated_at
        ),
        USER(),
        NOW()
    );
END$$

-- =============================================
-- TRIGGERS PARA VENDEDORES
-- =============================================

-- Trigger AFTER INSERT en vendedores
CREATE TRIGGER tr_sellers_after_insert
    AFTER INSERT ON sellers
    FOR EACH ROW
BEGIN
    INSERT INTO sellers_audit (
        seller_id, 
        action_type, 
        new_values,
        changed_by,
        changed_at
    ) VALUES (
        NEW.id,
        'INSERT',
        JSON_OBJECT(
            'id', NEW.id,
            'name', NEW.name,
            'email', NEW.email,
            'phone', NEW.phone,
            'address', NEW.address,
            'created_at', NEW.created_at
        ),
        USER(),
        NOW()
    );
END$$

-- Trigger AFTER UPDATE en vendedores
CREATE TRIGGER tr_sellers_after_update
    AFTER UPDATE ON sellers
    FOR EACH ROW
BEGIN
    -- Solo registrar si hubo cambios reales
    IF (OLD.name != NEW.name OR 
        OLD.email != NEW.email OR 
        COALESCE(OLD.phone, '') != COALESCE(NEW.phone, '') OR 
        COALESCE(OLD.address, '') != COALESCE(NEW.address, '')) THEN
        
        INSERT INTO sellers_audit (
            seller_id, 
            action_type, 
            old_values,
            new_values,
            changed_by,
            changed_at
        ) VALUES (
            NEW.id,
            'UPDATE',
            JSON_OBJECT(
                'id', OLD.id,
                'name', OLD.name,
                'email', OLD.email,
                'phone', OLD.phone,
                'address', OLD.address,
                'updated_at', OLD.updated_at
            ),
            JSON_OBJECT(
                'id', NEW.id,
                'name', NEW.name,
                'email', NEW.email,
                'phone', NEW.phone,
                'address', NEW.address,
                'updated_at', NEW.updated_at
            ),
            USER(),
            NOW()
        );
    END IF;
END$$

-- Trigger BEFORE DELETE en vendedores
CREATE TRIGGER tr_sellers_before_delete
    BEFORE DELETE ON sellers
    FOR EACH ROW
BEGIN
    -- Verificar si el vendedor tiene productos asociados
    DECLARE product_count INT DEFAULT 0;
    
    SELECT COUNT(*) INTO product_count 
    FROM products 
    WHERE seller_id = OLD.id;
    
    -- Si tiene productos, no permitir la eliminación
    IF product_count > 0 THEN
        SIGNAL SQLSTATE '45000' 
        SET MESSAGE_TEXT = 'No se puede eliminar el vendedor porque tiene productos asociados';
    END IF;
    
    -- Registrar la eliminación en auditoría
    INSERT INTO sellers_audit (
        seller_id, 
        action_type, 
        old_values,
        changed_by,
        changed_at
    ) VALUES (
        OLD.id,
        'DELETE',
        JSON_OBJECT(
            'id', OLD.id,
            'name', OLD.name,
            'email', OLD.email,
            'phone', OLD.phone,
            'address', OLD.address,
            'created_at', OLD.created_at,
            'updated_