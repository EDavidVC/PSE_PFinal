USE tienda_db;

DELETE FROM boleta;
DELETE FROM detalle_venta;
DELETE FROM venta;
DELETE FROM producto;
DELETE FROM categoria WHERE nombre = 'asdasd';
UPDATE categoria SET nombre = 'Legumbres' WHERE nombre = 'Legunbres';

INSERT INTO categoria (id_categoria, nombre, activo) VALUES
    (1, 'Abarrotes', 1),
    (2, 'Bebidas', 1),
    (3, 'Lácteos', 1),
    (4, 'Limpieza', 1),
    (13, 'Higiene', 1),
    (15, 'Legumbres', 1),
    (16, 'Frutas y Verduras', 1),
    (17, 'Carnes y Embutidos', 1),
    (18, 'Panadería', 1),
    (19, 'Snacks', 1),
    (20, 'Congelados', 1)
ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), activo = 1;

INSERT INTO producto (codigo_barras, nombre, id_categoria, precio, stock, activo) VALUES
    ('A001', 'Arroz Costeño 5 kg', 1, 24.90, 15, 1),
    ('A002', 'Azúcar rubia 1 kg', 1, 4.20, 25, 1),
    ('A003', 'Aceite vegetal 1 L', 1, 8.50, 18, 1),
    ('A004', 'Atún en lata 170 g', 1, 6.50, 24, 1),
    ('A005', 'Sal yodada 1 kg', 1, 1.50, 30, 1),
    ('A006', 'Lentejas 500 g', 1, 3.80, 12, 1),
    ('A007', 'Fideos tallarín 500 g', 1, 2.80, 22, 1),
    ('B001', 'Inca Kola 1.5 L', 2, 6.50, 12, 1),
    ('B002', 'Agua mineral 625 ml', 2, 1.50, 40, 1),
    ('B003', 'Jugo de naranja 1 L', 2, 7.90, 10, 1),
    ('B004', 'Café instantáneo 100 g', 2, 12.50, 8, 1),
    ('C001', 'Leche evaporada 400 g', 3, 4.20, 20, 1),
    ('C002', 'Yogur natural 1 L', 3, 6.90, 10, 1),
    ('C003', 'Queso fresco 250 g', 3, 8.50, 8, 1),
    ('C004', 'Mantequilla 200 g', 3, 7.20, 4, 1),
    ('D001', 'Detergente 1 kg', 4, 12.00, 10, 1),
    ('D002', 'Lejía 1 L', 4, 3.50, 15, 1),
    ('D003', 'Jabón de tocador 90 g', 4, 2.80, 25, 1),
    ('D004', 'Limpiador multiuso 500 ml', 4, 6.90, 12, 1),
    ('E001', 'Papel higiénico 4 rollos', 13, 6.50, 20, 1),
    ('E002', 'Pasta dental 90 g', 13, 4.90, 18, 1),
    ('E003', 'Shampoo 400 ml', 13, 13.90, 9, 1),
    ('E004', 'Desodorante 150 ml', 13, 11.50, 3, 1),
    ('F001', 'Frijol canario 500 g', 15, 5.20, 14, 1),
    ('F002', 'Arveja seca 500 g', 15, 4.30, 16, 1),
    ('G001', 'Manzana 1 kg', 16, 6.90, 20, 1),
    ('G002', 'Plátano 1 kg', 16, 3.20, 25, 1),
    ('G003', 'Tomate 1 kg', 16, 3.80, 18, 1),
    ('G004', 'Papa 1 kg', 16, 2.90, 30, 1),
    ('H001', 'Pollo entero 1 kg', 17, 12.90, 10, 1),
    ('H002', 'Carne molida 1 kg', 17, 18.50, 3, 1),
    ('H003', 'Salchicha 500 g', 17, 7.90, 12, 1),
    ('I001', 'Pan de molde 500 g', 18, 5.50, 15, 1),
    ('I002', 'Pan francés 1 kg', 18, 4.00, 20, 1),
    ('J001', 'Papas fritas 150 g', 19, 3.50, 24, 1),
    ('J002', 'Galletas surtidas 6 pack', 19, 4.90, 18, 1),
    ('J003', 'Chocolate 90 g', 19, 3.80, 20, 1),
    ('K001', 'Helado 1 L', 20, 12.90, 4, 1),
    ('K002', 'Verduras congeladas 500 g', 20, 7.50, 10, 1)
ON DUPLICATE KEY UPDATE
    nombre = VALUES(nombre), id_categoria = VALUES(id_categoria),
    precio = VALUES(precio), stock = VALUES(stock), activo = 1;

DELETE FROM usuario WHERE username IN ('asdasd', 'cajero', 'mariano');

SELECT 'categorias' AS tabla, COUNT(*) AS filas FROM categoria
UNION ALL SELECT 'productos', COUNT(*) FROM producto
UNION ALL SELECT 'usuarios', COUNT(*) FROM usuario;
