-- Script para insertar productos de prueba con IDs correctos
-- Usar las categorías existentes: 1=Bebidas, 2=Alimentos, 20=Lácteos, 21=Limpieza, 22=Panadería
-- Usar los proveedores existentes

INSERT INTO productos (nombre, descripcion, codigo, codigo_barras, precio_compra, precio_venta, stock_actual, stock_minimo, stock_maximo, unidad_medida, fecha_vencimiento, activo, fecha_creacion, categoria_id, proveedor_id) VALUES
('Coca Cola 350ml', 'Bebida gaseosa sabor cola', 'BEB001', '7501234567890', 1200.00, 2000.00, 150, 20, 300, 'unidades', '2025-12-31', true, NOW(), 1, 1),
('Pepsi 350ml', 'Bebida gaseosa sabor cola', 'BEB002', '7501234567891', 1100.00, 1900.00, 100, 15, 250, 'unidades', '2025-11-30', true, NOW(), 1, 2),
('Agua Cristal 500ml', 'Agua purificada', 'BEB003', '7501234567892', 500.00, 1000.00, 200, 30, 400, 'unidades', '2026-06-30', true, NOW(), 1, 24),
('Papas Margarita Original', 'Papas fritas sabor natural', 'ALI001', '7501234567893', 1500.00, 2500.00, 80, 10, 150, 'unidades', '2025-08-15', true, NOW(), 2, 23),
('Doritos Nacho', 'Tortillas de maíz sabor nacho', 'ALI002', '7501234567894', 2000.00, 3200.00, 60, 8, 120, 'unidades', '2025-09-20', true, NOW(), 2, 23),
('Arroz Diana 500g', 'Arroz blanco premium', 'ALI003', '7501234567895', 1800.00, 2800.00, 90, 15, 180, 'unidades', '2026-03-15', true, NOW(), 2, 23),
('Leche Alquería 1L', 'Leche entera pasteurizada', 'LAC001', '7501234567896', 2800.00, 4200.00, 50, 12, 100, 'litros', '2025-10-15', true, NOW(), 20, 3),
('Queso Campesino 500g', 'Queso fresco campesino', 'LAC002', '7501234567897', 8000.00, 12000.00, 25, 5, 50, 'unidades', '2025-10-20', true, NOW(), 20, 3),
('Detergente Fab 1Kg', 'Detergente en polvo para ropa', 'LIM001', '7501234567898', 4500.00, 7000.00, 40, 8, 80, 'unidades', NULL, true, NOW(), 21, 25),
('Pan Tajado Bimbo', 'Pan de molde tajado integral', 'PAN001', '7501234567899', 3200.00, 4800.00, 35, 10, 70, 'unidades', '2025-10-12', true, NOW(), 22, 5);
