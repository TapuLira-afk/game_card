USE card_db;

-- ==========================================
-- 1. INSERTAR TIPOS
-- ==========================================
INSERT INTO Tipo (id, nombre, url_img) VALUES 
(1, 'Fuego', './static/img/tipos/fuego.webp'),
(2, 'Planta', './static/img/tipos/planta.webp'),
(3, 'Agua', './static/img/tipos/agua.webp'),
(4, 'Woke', './static/img/tipos/chuche.webp'),
(5, 'Racista', './static/img/tipos/lodo.webp');

-- ==========================================
-- 2. INSERTAR EFECTIVIDADES Y DEBILIDADES
-- ==========================================
INSERT INTO tipo_efectividades (tipo_id, efectividad_id) VALUES 
(1,2),
(2,3),
(3,1),
(4,5),
(5,1),
(5,2),
(5,3);

-- Debilidades (Tipo_id es débil contra debilidad_id)
INSERT INTO tipo_debilidades (tipo_id, debilidad_id) VALUES 
(1, 3), 
(1, 5), 
(2, 1), 
(2, 5),
(3, 2),
(3, 5),
(5, 4);

-- ==========================================
-- 3. INSERTAR ATAQUES (Tabla Ataque)
-- ==========================================
-- ==========================================
-- 3.1 20 ATAQUES DE GOLPE DIRECTO (Enfocados en Ataque)
-- ==========================================
INSERT INTO Ataque (nombre, modo, ataque_valor, ataque_resquicio, defensa_valor, defensa_resquicio) VALUES
('Placaje', 'GOLPE_DIRECTO', 40.0, 0.0, 0.0, 0.0),
('Arañazo', 'GOLPE_DIRECTO', 40.0, 0.0, 0.0, 0.0),
('Ascuas', 'GOLPE_DIRECTO', 40.0, 10.0, 0.0, 0.0),
('Pistola Agua', 'GOLPE_DIRECTO', 40.0, 10.0, 0.0, 0.0),
('Hoja Afilada', 'GOLPE_DIRECTO', 55.0, 5.0, 0.0, 0.0),
('Picotazo', 'GOLPE_DIRECTO', 35.0, 0.0, 0.0, 0.0),
('Mordisco', 'GOLPE_DIRECTO', 60.0, 5.0, 0.0, 0.0),
('Puño Trueno', 'GOLPE_DIRECTO', 75.0, 15.0, 0.0, 0.0),
('Lanzallamas', 'GOLPE_DIRECTO', 90.0, 10.0, 0.0, 0.0),
('Burbuja', 'GOLPE_DIRECTO', 40.0, 20.0, 0.0, 0.0),
('Latigazo', 'GOLPE_DIRECTO', 45.0, 0.0, 0.0, 0.0),
('Roca Afilada', 'GOLPE_DIRECTO', 100.0, 5.0, 0.0, 0.0),
('Bola Sombra', 'GOLPE_DIRECTO', 80.0, 0.0, 0.0, 0.0),
('Tajo Umbrío', 'GOLPE_DIRECTO', 70.0, 15.0, 0.0, 0.0),
('Viento Helado', 'GOLPE_DIRECTO', 55.0, 10.0, 0.0, 0.0),
('Chispazo', 'GOLPE_DIRECTO', 65.0, 20.0, 0.0, 0.0),
('Terremoto', 'GOLPE_DIRECTO', 100.0, 0.0, 0.0, 0.0),
('Psíquico', 'GOLPE_DIRECTO', 90.0, 0.0, 0.0, 0.0),
('Golpe Aéreo', 'GOLPE_DIRECTO', 60.0, 0.0, 0.0, 0.0),
('Puya Nociva', 'GOLPE_DIRECTO', 80.0, 10.0, 0.0, 0.0);

-- ==========================================
-- 3.2 20 ATAQUES DE GOLPE DIRECTO (Enfocados en Defensa)
-- ==========================================
INSERT INTO Ataque (nombre, modo, ataque_valor, ataque_resquicio, defensa_valor, defensa_resquicio) VALUES
('Muro Solar', 'GOLPE_DIRECTO', 0.0, 0.0, 120.0, 5.0),
('Barrera Eléctrica', 'GOLPE_DIRECTO', 0.0, 0.0, 90.0, 10.0),
('Muro Gélido', 'GOLPE_DIRECTO', 0.0, 0.0, 110.0, 0.0),
('Marea Protectora', 'GOLPE_DIRECTO', 0.0, 0.0, 90.0, 15.0),
('Muro de Rocas', 'GOLPE_DIRECTO', 0.0, 0.0, 75.0, 5.0),
('Guardia Glacial', 'GOLPE_DIRECTO', 0.0, 0.0, 75.0, 10.0),
('Defensa Ígnea', 'GOLPE_DIRECTO', 0.0, 0.0, 65.0, 15.0),
('Escudo Voltio', 'GOLPE_DIRECTO', 0.0, 0.0, 80.0, 0.0),
('Manto Ígneo', 'GOLPE_DIRECTO', 0.0, 0.0, 100.0, 5.0),
('Coraza de Agua', 'GOLPE_DIRECTO', 0.0, 0.0, 110.0, 0.0),
('Barrera Energética', 'GOLPE_DIRECTO', 0.0, 0.0, 90.0, 0.0),
('Escama Dragón', 'GOLPE_DIRECTO', 0.0, 0.0, 85.0, 10.0),
('Barrera Ígnea', 'GOLPE_DIRECTO', 0.0, 0.0, 60.0, 20.0),
('Cruz Guardiana', 'GOLPE_DIRECTO', 0.0, 0.0, 80.0, 0.0),
('Bote Evasivo', 'GOLPE_DIRECTO', 0.0, 0.0, 85.0, 0.0),
('Fortaleza Rocosa', 'GOLPE_DIRECTO', 0.0, 0.0, 75.0, 15.0),
('Burbuja Protectora', 'GOLPE_DIRECTO', 0.0, 0.0, 65.0, 10.0),
('Manto Umbrío', 'GOLPE_DIRECTO', 0.0, 0.0, 60.0, 0.0),
('Esfera Guardiana', 'GOLPE_DIRECTO', 0.0, 0.0, 80.0, 0.0),
('Foco Protector', 'GOLPE_DIRECTO', 0.0, 0.0, 95.0, 5.0);

-- ==========================================
-- 3.3 10 ATAQUES DE SUBIDA DE STAT
-- ==========================================
-- 5 Enfocados en Ataque
INSERT INTO Ataque (nombre, modo, ataque_valor, ataque_resquicio, defensa_valor, defensa_resquicio) VALUES
('Danza Espada', 'SUBIDA_STAT', 2.0, 0.0, 0.0, 0.0), 
('Meditación', 'SUBIDA_STAT', 1.0, 0.0, 0.0, 0.0),
('Grito de Guerra', 'SUBIDA_STAT', 1.0, 0.0, 0.0, 0.0),
('Afilado', 'SUBIDA_STAT', 1.0, 0.0, 0.0, 0.0),
('Fuerza Bruta', 'SUBIDA_STAT', 2.0, 0.0, 0.0, 0.0);

-- 5 Enfocados en Defensa
INSERT INTO Ataque (nombre, modo, ataque_valor, ataque_resquicio, defensa_valor, defensa_resquicio) VALUES
('Defensa Férrea', 'SUBIDA_STAT', 0.0, 0.0, 2.0, 0.0), 
('Amnesia', 'SUBIDA_STAT', 0.0, 0.0, 2.0, 0.0),
('Armadura Ácida', 'SUBIDA_STAT', 0.0, 0.0, 2.0, 0.0),
('Refugio', 'SUBIDA_STAT', 0.0, 0.0, 1.0, 0.0),
('Pantalla de Humo', 'SUBIDA_STAT', 0.0, 0.0, 1.0, 0.0);

-- ==========================================
-- 4. CRIATURAS
-- ==========================================
INSERT INTO Criatura (id, nombre, tipo_id, nivel_ataque, nivel_defensa, vida, url_img, valor, posicion) VALUES
-- Exodia: Nivel de ataque y defensa desorbitado. Vida masiva.
(1, 'Exodias', 1, 999, 999, 9999, 'exodias-cabeza.webp', 999, 'ATAQUE'),
(2, 'Franchu', 5, 85, 40, 100, 'franchu.webp', 150, 'ATAQUE'),
(3, 'Jaimito', 4, 10, 95, 50, 'jaimito.webp', 10, 'ATAQUE'),
(4, 'Maria', 3, 5, 99, 420, 'maria.webp', 420, 'ATAQUE'),
(5, 'M.Rajoy', 2, 50, 50, 77, 'rajoy.webp', 100, 'ATAQUE');