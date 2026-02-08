-- =============================================
-- Script: 6_insert_initial_data.sql
-- Descripción: Inserción de datos iniciales para pruebas y desarrollo
-- Autor: Sistema
-- Fecha: 2025-09-07
-- =============================================

-- Usar la base de datos
USE tienda_online;

-- =============================================
-- INSERTAR VENDEDORES DE PRUEBA
-- =============================================

-- Limpiar datos existentes (solo para desarrollo/testing)
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE products_audit;
TRUNCATE TABLE sellers_audit;
TRUNCATE TABLE products;
TRUNCATE TABLE sellers;
SET FOREIGN_KEY_CHECKS = 1;

-- Insertar vendedores de prueba
INSERT INTO sellers (name, email, phone, address) VALUES
('María González Tech', 'maria.gonzalez@techstore.com', '+57-300-1234567', 'Carrera 15 #23-45, Bogotá, Colombia'),
('Juan Carlos Electrónicos', 'juan.carlos@electronicos.co', '+57-310-9876543', 'Avenida 19 #45-67, Medellín, Colombia'),
('Ana Patricia Moda', 'ana.patricia@modaventas.com', '+57-320-5551234', 'Calle 72 #11-22, Cali, Colombia'),
('Roberto Silva Sports', 'roberto.silva@deportes.net', '+57-315-7778888', 'Transversal 8 #34-56, Barranquilla, Colombia'),
('Sofía Martínez Hogar', 'sofia.martinez@hogarplus.co', '+57-305-4443333', 'Diagonal 25 #67-89, Bucaramanga, Colombia'),
('Carlos Mendoza Libros', 'carlos.mendoza@libreria.edu', '+57-312-2229999', 'Carrera 7 #45-123, Tunja, Colombia'),
('Lucía Ramírez Beauty', 'lucia.ramirez@belleza.shop', '+57-318-6665555', 'Calle 53 #23-78, Pereira, Colombia'),
('Diego Herrera Auto', 'diego.herrera@autopartes.com', '+57-301-1117777', 'Autopista Norte #78-45, Manizales, Colombia');

-- =============================================
-- INSERTAR PRODUCTOS DE PRUEBA
-- =============================================

-- Productos de María González Tech (Tecnología)
INSERT INTO products (name, description, price, stock, seller_id) VALUES
('Laptop ASUS VivoBook 15', 'Laptop con procesador Intel Core i5, 8GB RAM, 256GB SSD, pantalla 15.6 pulgadas', 2150000.00, 15, 1),
('Mouse Inalámbrico Logitech', 'Mouse óptico inalámbrico con tecnología 2.4GHz, alcance 10 metros', 89000.00, 45, 1),
('Teclado Mecánico RGB', 'Teclado mecánico gaming con retroiluminación RGB y switches azules', 245000.00, 20, 1),
('Monitor Samsung 24 pulgadas', 'Monitor LED Full HD 1920x1080, entrada HDMI y VGA', 650000.00, 8, 1),
('Webcam HD 1080p', 'Cámara web con micrófono integrado, compatible con Windows y Mac', 125000.00, 30, 1);

-- Productos de Juan Carlos Electrónicos (Electrónicos)
INSERT INTO products (name, description, price, stock, seller_id) VALUES
('Smartphone Samsung Galaxy A54', 'Teléfono Android con pantalla AMOLED 6.4", 128GB almacenamiento, cámara 50MP', 1350000.00, 25, 2),
('Audífonos Bluetooth Sony', 'Audífonos inalámbricos con cancelación de ruido, 30 horas de batería', 380000.00, 35, 2),
('Tablet iPad Air 64GB', 'Tablet Apple con pantalla Liquid Retina 10.9", chip A14 Bionic', 2450000.00, 12, 2),
('Cargador Inalámbrico Rápido', 'Base de carga inalámbrica compatible con Qi, carga rápida 15W', 95000.00, 50, 2),
('Parlante Bluetooth JBL', 'Parlante portátil resistente al agua IPX7, 12 horas de reproducción', 280000.00, 18, 2);

-- Productos de Ana Patricia Moda (Ropa y Accesorios)
INSERT INTO products (name, description, price, stock, seller_id) VALUES
('Vestido Casual Primavera', 'Vestido de algodón estampado floral, manga corta, tallas S-XL', 135000.00, 40, 3),
('Jeans Skinny Mujer', 'Pantalón de mezclilla ajustado, tiro medio, disponible en azul y negro', 89000.00, 60, 3),
('Blusa Elegante Oficina', 'Blusa de poliéster con cuello en V, ideal para trabajo, varios colores', 75000.00, 55, 3),
('Zapatos Deportivos Unisex', 'Tenis para running con suela acolchada, disponibles en varias tallas', 195000.00, 30, 3),
('Bolso de Mano Cuero', 'Cartera de cuero sintético con múltiples compartimentos, correa ajustable', 145000.00, 25, 3);

-- Productos de Roberto Silva Sports (Deportes)
INSERT INTO products (name, description, price, stock, seller_id) VALUES
('Balón de Fútbol Profesional', 'Balón FIFA Quality certificado, cuero sintético, tamaño oficial', 85000.00, 40, 4),
('Raqueta de Tenis Wilson', 'Raqueta de grafito para jugadores intermedios, grip 4 3/8', 320000.00, 15, 4),
('Guantes de Boxeo 12oz', 'Guantes de entrenamiento con espuma de alta densidad, cierre con velcro', 125000.00, 22, 4),
('Bicicleta Montaña 21 Velocidades', 'Bicicleta todo terreno con marco de aluminio, frenos de disco', 1850000.00, 8, 4),
('Caminadora Eléctrica Plegable', 'Caminadora para casa con motor 2.5HP, velocidad máxima 12 km/h', 2200000.00, 5, 4);

-- Productos de Sofía Martínez Hogar (Hogar y Jardín)
INSERT INTO products (name, description, price, stock, seller_id) VALUES
('Juego de Sábanas Queen', 'Sábanas de algodón 100%, incluye funda de almohada, varios colores', 125000.00, 35, 5),
('Licuadora de Vidrio 1.5L', 'Licuadora con jarra de vidrio, 5 velocidades, cuchillas de acero inoxidable', 185000.00, 20, 5),
('Set de Ollas Antiadherentes', 'Juego de 7 piezas con recubrimiento cerámico, apto para inducción', 345000.00, 12, 5),
('Aspiradora Robot Inteligente', 'Robot aspirador con navegación láser, control por app móvil', 1450000.00, 6, 5),
('Plantas Decorativas Maceta', 'Set de 3 plantas suculentas con macetas de cerámica decorativas', 65000.00, 80, 5);

-- Productos de Carlos Mendoza Libros (Libros y Educación)
INSERT INTO products (name, description, price, stock, seller_id) VALUES
('Cien Años de Soledad - García Márquez', 'Novela clásica de la literatura latinoamericana, edición de bolsillo', 45000.00, 100, 6),
('Manual de Programación Java', 'Libro técnico para aprender Java desde cero, incluye ejercicios prácticos', 85000.00, 25, 6),
('Atlas Mundial Geográfico', 'Atlas actualizado con mapas detallados de todos los continentes', 95000.00, 15, 6),
('Diccionario Español-Inglés', 'Diccionario bilingüe con más de 50,000 entradas, incluye pronunciación', 55000.00, 30, 6),
('Cuaderno Universitario 100 Hojas', 'Cuaderno rayado con espiral, papel de alta calidad, tamaño carta', 8500.00, 200, 6);

-- Productos de Lucía Ramírez Beauty (Belleza y Cuidado Personal)
INSERT INTO products (name, description, price, stock, seller_id) VALUES
('Crema Hidratante Facial SPF 30', 'Crema facial con protección solar, para todo tipo de piel, 50ml', 75000.00, 45, 7),
('Shampoo Nutritivo Argán', 'Shampoo con aceite de argán para cabello seco y dañado, 400ml', 35000.00, 60, 7),
('Kit de Maquillaje Básico', 'Set de maquillaje con base, polvo, rubor, sombras y labial', 185000.00, 20, 7),
('Perfume Unisex Citrus Fresh', 'Fragancia fresca con notas cítricas, presentación 100ml', 145000.00, 25, 7),
('Mascarilla Facial Hidratante', 'Mascarilla de tela con ácido hialurónico, caja de 10 unidades', 95000.00, 40, 7);

-- Productos de Diego Herrera Auto (Autopartes y Accesorios)
INSERT INTO products (name, description, price, stock, seller_id) VALUES
('Aceite Motor Sintético 5W-30', 'Aceite de motor de alta calidad para vehículos modernos, galón', 85000.00, 50, 8),
('Filtro de Aire Universal', 'Filtro de aire de alta eficiencia, compatible con múltiples modelos', 45000.00, 80, 8),
('Batería 12V 60Ah', 'Batería libre de mantenimiento para automóviles medianos, garantía 18 meses', 320000.00, 15, 8),
('Llanta 185/65R15', 'Llanta radial para automóvil, excelente tracción en húmedo y seco', 280000.00, 32, 8),
('Kit Herramientas Automotriz', 'Set de herramientas básicas para mantenimiento vehicular, 45 piezas', 195000.00, 10, 8);

-- =============================================
-- VERIFICACIÓN DE DATOS INSERTADOS
-- =============================================

-- Mostrar resumen de vendedores insertados
SELECT 'VENDEDORES INSERTADOS:' AS informacion;
SELECT 
    id,
    name AS nombre,
    email,
    phone AS telefono
FROM sellers 
ORDER BY id;

-- Mostrar resumen de productos por vendedor
SELECT 'PRODUCTOS POR VENDEDOR:' AS informacion;
SELECT 
    s.name AS vendedor,
    COUNT(p.id) AS total_productos,
    SUM(p.stock) AS stock_total,
    ROUND(AVG(p.price), 2) AS precio_promedio,
    ROUND(SUM(p.price * p.stock), 2) AS valor_inventario
FROM sellers s
LEFT JOIN products p ON s.id = p.seller_id
GROUP BY s.id, s.name
ORDER BY s.id;

-- Mostrar estadísticas generales
SELECT 'ESTADÍSTICAS GENERALES:' AS informacion;
SELECT 
    (SELECT COUNT(*) FROM sellers) AS total_vendedores,
    (SELECT COUNT(*) FROM products) AS total_productos,
    (SELECT SUM(stock) FROM products) AS stock_total,
    (SELECT ROUND(AVG(price), 2) FROM products) AS precio_promedio,
    (SELECT ROUND(SUM(price * stock), 2) FROM products) AS valor_total_inventario;

-- Mostrar productos más caros y más baratos
SELECT 'PRODUCTOS DESTACADOS:' AS informacion;
(SELECT 'MÁS CARO' AS tipo, name AS producto, price AS precio, stock 
 FROM products 
 ORDER BY price DESC 
 LIMIT 1)
UNION ALL
(SELECT 'MÁS BARATO' AS tipo, name AS producto, price AS precio, stock 
 FROM products 
 ORDER BY price ASC 
 LIMIT 1)
UNION ALL
(SELECT 'MAYOR STOCK' AS tipo, name AS producto, price AS precio, stock 
 FROM products 
 ORDER BY stock DESC 
 LIMIT 1);

-- Mensaje de confirmación
SELECT 'Datos iniciales insertados exitosamente:' AS resultado
UNION ALL
SELECT '✓ 8 vendedores de diferentes categorías'
UNION ALL
SELECT '✓ 40 productos variados con stock'
UNION ALL
SELECT '✓ Datos realistas para Colombia'
UNION ALL
SELECT '✓ Precios en pesos colombianos'
UNION ALL
SELECT '✓ Categorías: Tecnología, Electrónicos, Moda, Deportes'
UNION ALL
SELECT '✓ Categorías: Hogar, Libros, Belleza, Autopartes'
UNION ALL
SELECT '✓ Triggers de auditoría activados'
UNION ALL
SELECT '✓ Base de datos lista para desarrollo y pruebas';