-- Script para insertar datos de prueba en el sistema de inventario
-- Ejecutar después de que las tablas estén creadas

-- Insertar categorías
INSERT INTO categorias (nombre, descripcion, activo, fecha_creacion) VALUES
('Bebidas', 'Bebidas refrescantes y energéticas', true, NOW()),
('Snacks', 'Aperitivos y bocadillos', true, NOW()),
('Lácteos', 'Productos lácteos y derivados', true, NOW()),
('Limpieza', 'Productos de limpieza para el hogar', true, NOW()),
('Panadería', 'Productos de panadería y repostería', true, NOW());

-- Insertar proveedores
INSERT INTO proveedores (nombre, ruc_nit, email, telefono, direccion, ciudad, pais, activo, fecha_creacion) VALUES
('Distribuidora Central S.A.', '12345678901', 'ventas@distribuidora.com', '555-0001', 'Av. Principal 123', 'Ciudad Central', 'Colombia', true, NOW()),
('Alimentos Del Norte Ltda.', '98765432109', 'contacto@alimentosnorte.com', '555-0002', 'Calle 45 #67-89', 'Medellín', 'Colombia', true, NOW()),
('Productos Frescos SAS', '11223344556', 'info@productosfrescos.com', '555-0003', 'Carrera 15 #32-10', 'Bogotá', 'Colombia', true, NOW()),
('Limpieza Total S.A.', '55667788990', 'pedidos@limpiezatotal.com', '555-0004', 'Zona Industrial Km 5', 'Cali', 'Colombia', true, NOW()),
('Panadería Artesanal Ltda.', '99887766554', 'ventas@panaderiaartesanal.com', '555-0005', 'Centro Comercial Plaza', 'Barranquilla', 'Colombia', true, NOW());

-- Insertar productos
INSERT INTO productos (nombre, descripcion, codigo, codigo_barras, precio_compra, precio_venta, stock_actual, stock_minimo, stock_maximo, unidad_medida, fecha_vencimiento, activo, fecha_creacion, categoria_id, proveedor_id) VALUES
('Coca Cola 350ml', 'Bebida gaseosa sabor cola', 'BEB001', '7501234567890', 1200.00, 2000.00, 150, 20, 300, 'unidades', '2025-12-31', true, NOW(), 1, 1),
('Pepsi 350ml', 'Bebida gaseosa sabor cola', 'BEB002', '7501234567891', 1100.00, 1900.00, 100, 15, 250, 'unidades', '2025-11-30', true, NOW(), 1, 1),
('Agua Cristal 500ml', 'Agua purificada', 'BEB003', '7501234567892', 500.00, 1000.00, 200, 30, 400, 'unidades', '2026-06-30', true, NOW(), 1, 3),
('Papas Margarita Original', 'Papas fritas sabor natural', 'SNK001', '7501234567893', 1500.00, 2500.00, 80, 10, 150, 'unidades', '2025-08-15', true, NOW(), 2, 2),
('Doritos Nacho', 'Tortillas de maíz sabor nacho', 'SNK002', '7501234567894', 2000.00, 3200.00, 60, 8, 120, 'unidades', '2025-09-20', true, NOW(), 2, 2),
('Leche Alquería 1L', 'Leche entera pasteurizada', 'LAC001', '7501234567895', 2800.00, 4200.00, 50, 12, 100, 'litros', '2025-10-15', true, NOW(), 3, 3),
('Queso Campesino 500g', 'Queso fresco campesino', 'LAC002', '7501234567896', 8000.00, 12000.00, 25, 5, 50, 'unidades', '2025-10-20', true, NOW(), 3, 3),
('Detergente Fab 1Kg', 'Detergente en polvo para ropa', 'LIM001', '7501234567897', 4500.00, 7000.00, 40, 8, 80, 'unidades', NULL, true, NOW(), 4, 4),
('Jabón Rey 150g', 'Jabón de tocador antibacterial', 'LIM002', '7501234567898', 1200.00, 2000.00, 120, 20, 200, 'unidades', NULL, true, NOW(), 4, 4),
('Pan Tajado Bimbo', 'Pan de molde tajado integral', 'PAN001', '7501234567899', 3200.00, 4800.00, 35, 10, 70, 'unidades', '2025-10-12', true, NOW(), 5, 5);

-- Verificar los datos insertados
SELECT 'Categorías insertadas:' as info;
SELECT id, nombre, activo FROM categorias ORDER BY id;

SELECT 'Proveedores insertados:' as info;
SELECT id, nombre, ciudad FROM proveedores ORDER BY id;

SELECT 'Productos insertados:' as info;
SELECT p.id, p.nombre, p.codigo, c.nombre as categoria, pr.nombre as proveedor, p.stock_actual
FROM productos p 
JOIN categorias c ON p.categoria_id = c.id 
LEFT JOIN proveedores pr ON p.proveedor_id = pr.id 
ORDER BY p.id;
