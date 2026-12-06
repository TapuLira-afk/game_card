-- ============================================================
-- game_card — Script completo: DDL + datos semilla (JPA-compatible)
-- Tablas: Tipo, TipoPartida, Ataque, ReglasMazo, Criatura, Mazo, Partida
-- Join tables: tipo_debilidades, tipo_efectividades, criatura_ataque, mazo_criatura
-- Idempotente: borra y recrea tablas, luego carga datos de referencia.
-- ============================================================

USE card_db;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS mazo_criatura;
DROP TABLE IF EXISTS criatura_ataque;
DROP TABLE IF EXISTS tipo_efectividades;
DROP TABLE IF EXISTS tipo_debilidades;
DROP TABLE IF EXISTS Partida;
DROP TABLE IF EXISTS Mazo;
DROP TABLE IF EXISTS Criatura;
DROP TABLE IF EXISTS ReglasMazo;
DROP TABLE IF EXISTS TipoPartida;
DROP TABLE IF EXISTS Ataque;
DROP TABLE IF EXISTS Tipo;
SET FOREIGN_KEY_CHECKS = 1;

-- ============ DDL: TABLAS INDEPENDIENTES ============
CREATE TABLE Tipo (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    estilo VARCHAR(255) NOT NULL,
    url_img VARCHAR(255)
);

CREATE TABLE TipoPartida (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    rondas BIGINT NOT NULL
);

CREATE TABLE Ataque (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL UNIQUE,
    modo VARCHAR(50) NOT NULL,
    ataque_valor DOUBLE,
    ataque_resquicio DOUBLE,
    defensa_valor DOUBLE,
    defensa_resquicio DOUBLE,
    coste_estamina INT NOT NULL
);

CREATE TABLE ReglasMazo (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    cartas_distintas BIGINT NOT NULL,
    coste_total BIGINT NOT NULL,
    element_critura BIGINT NOT NULL,
    estamina BIGINT NOT NULL
);

-- ============ DDL: TABLAS CON FK ============
CREATE TABLE Criatura (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL UNIQUE,
    tipo_id BIGINT,
    nivel_ataque INT NOT NULL,
    nivel_defensa INT NOT NULL,
    vida BIGINT NOT NULL,
    url_img VARCHAR(255),
    valor BIGINT NOT NULL,
    posicion VARCHAR(50),
    FOREIGN KEY (tipo_id) REFERENCES Tipo(id)
);

CREATE TABLE Mazo (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    estamina BIGINT NOT NULL
);

CREATE TABLE Partida (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    mazo_local_id BIGINT NOT NULL,
    mazo_visitante_id BIGINT NOT NULL,
    resultado VARCHAR(50) NOT NULL,
    tipo_partida_id BIGINT NOT NULL,
    rondas BIGINT NOT NULL,
    rondas_empatadas BIGINT NOT NULL,
    marc_local BIGINT NOT NULL,
    marc_visitante BIGINT NOT NULL,
    FOREIGN KEY (mazo_local_id) REFERENCES Mazo(id),
    FOREIGN KEY (mazo_visitante_id) REFERENCES Mazo(id),
    FOREIGN KEY (tipo_partida_id) REFERENCES TipoPartida(id)
);

-- ============ DDL: TABLAS INTERMEDIAS ============
CREATE TABLE tipo_debilidades (
    tipo_id BIGINT NOT NULL,
    debilidad_id BIGINT NOT NULL,
    PRIMARY KEY (tipo_id, debilidad_id),
    FOREIGN KEY (tipo_id) REFERENCES Tipo(id),
    FOREIGN KEY (debilidad_id) REFERENCES Tipo(id)
);

CREATE TABLE tipo_efectividades (
    tipo_id BIGINT NOT NULL,
    efectividad_id BIGINT NOT NULL,
    PRIMARY KEY (tipo_id, efectividad_id),
    FOREIGN KEY (tipo_id) REFERENCES Tipo(id),
    FOREIGN KEY (efectividad_id) REFERENCES Tipo(id)
);

CREATE TABLE criatura_ataque (
    criatura_id BIGINT NOT NULL,
    ataque_id BIGINT NOT NULL,
    PRIMARY KEY (criatura_id, ataque_id),
    FOREIGN KEY (criatura_id) REFERENCES Criatura(id),
    FOREIGN KEY (ataque_id) REFERENCES Ataque(id)
);

CREATE TABLE mazo_criatura (
    mazo_id BIGINT NOT NULL,
    criatura_id BIGINT NOT NULL,
    PRIMARY KEY (mazo_id, criatura_id),
    FOREIGN KEY (mazo_id) REFERENCES Mazo(id),
    FOREIGN KEY (criatura_id) REFERENCES Criatura(id)
);

-- ============ DATOS SEMILLA ============
-- 1. TIPOS
INSERT IGNORE INTO tipo (id, nombre, url_img, estilo) VALUES 
(1, 'Fuego', './static/img/tipos/fuego.webp', 'es-fuego'),
(2, 'Planta', './static/img/tipos/planta.webp','es-planta'),
(3, 'Agua', './static/img/tipos/agua.webp', 'es-agua'),
(4, 'Woke', './static/img/tipos/chuche.webp', 'es-woke'),
(5, 'Racista', './static/img/tipos/lodo.webp', 'es-racista');

-- ==========================================
-- 2. INSERTAR EFECTIVIDADES Y DEBILIDADES
-- ==========================================
INSERT IGNORE INTO tipo_efectividades (tipo_id, efectividad_id) VALUES 
(1,2),
(2,3),
(3,1),
(4,5),
(5,1),
(5,2),
(5,3);

-- Debilidades (Tipo_id es débil contra debilidad_id)
INSERT IGNORE INTO tipo_debilidades (tipo_id, debilidad_id) VALUES 
(1, 3), 
(1, 5), 
(2, 1), 
(2, 5),
(3, 2),
(3, 5),
(5, 4);

-- -- 3. TIPOS DE PARTIDA (Tabla TipoPartida)
-- INSERT INTO TipoPartida (id, nombre, rondas) VALUES
-- (1, 'Corta', 3),
-- (2, 'Media', 5),
-- (3, 'Larga', 10);

-- -- 4. REGLAS DE MAZO (Tabla ReglasMazo)
-- INSERT INTO ReglasMazo (id, nombre, cartas_distintas, coste_total, element_critura, estamina) VALUES
-- (1, 'Reglas por defecto', 6, 30, 3, 40);

-- -- 5. MAZOS (Tabla Mazo)
-- INSERT INTO Mazo (id, nombre, estamina) VALUES
-- (1, 'Mazo Fuego', 30),
-- (2, 'Mazo Agua', 30);

-- ==========================================
-- 6. INSERTAR ATAQUES (Tabla Ataque)
-- 6.1 20 ATAQUES DE GOLPE DIRECTO (Enfocados en Ataque)
-- ==========================================
INSERT IGNORE INTO ataque (nombre, modo, ataque_valor, ataque_resquicio, defensa_valor, defensa_resquicio, coste_estamina) VALUES
('Placaje', 'GOLPE_DIRECTO', 40.0, 0.0, 0.0, 0.0, 2),
('Arañazo', 'GOLPE_DIRECTO', 40.0, 0.0, 0.0, 0.0, 2),
('Ascuas', 'GOLPE_DIRECTO', 40.0, 10.0, 0.0, 0.0, 3),
('Pistola Agua', 'GOLPE_DIRECTO', 40.0, 10.0, 0.0, 0.0, 3),
('Hoja Afilada', 'GOLPE_DIRECTO', 55.0, 5.0, 0.0, 0.0, 3),
('Picotazo', 'GOLPE_DIRECTO', 35.0, 0.0, 0.0, 0.0, 2),
('Mordisco', 'GOLPE_DIRECTO', 60.0, 5.0, 0.0, 0.0, 4),
('Puño Trueno', 'GOLPE_DIRECTO', 75.0, 15.0, 0.0, 0.0, 5),
('Lanzallamas', 'GOLPE_DIRECTO', 90.0, 10.0, 0.0, 0.0, 5),
('Burbuja', 'GOLPE_DIRECTO', 40.0, 20.0, 0.0, 0.0, 3),
('Latigazo', 'GOLPE_DIRECTO', 45.0, 0.0, 0.0, 0.0, 3),
('Roca Afilada', 'GOLPE_DIRECTO', 100.0, 5.0, 0.0, 0.0, 6),
('Bola Sombra', 'GOLPE_DIRECTO', 80.0, 0.0, 0.0, 0.0, 4),
('Tajo Umbrío', 'GOLPE_DIRECTO', 70.0, 15.0, 0.0, 0.0, 5),
('Viento Helado', 'GOLPE_DIRECTO', 55.0, 10.0, 0.0, 0.0, 4),
('Chispazo', 'GOLPE_DIRECTO', 65.0, 20.0, 0.0, 0.0, 5),
('Terremoto', 'GOLPE_DIRECTO', 100.0, 0.0, 0.0, 0.0, 5),
('Psíquico', 'GOLPE_DIRECTO', 90.0, 0.0, 0.0, 0.0, 5),
('Golpe Aéreo', 'GOLPE_DIRECTO', 60.0, 0.0, 0.0, 0.0, 3),
('Puya Nociva', 'GOLPE_DIRECTO', 80.0, 10.0, 0.0, 0.0, 5);

-- ==========================================
-- 6.2 20 ATAQUES DE GOLPE DIRECTO (Enfocados en Defensa)
-- ==========================================
INSERT IGNORE INTO ataque (nombre, modo, ataque_valor, ataque_resquicio, defensa_valor, defensa_resquicio, coste_estamina) VALUES
('Muro Solar', 'GOLPE_DIRECTO', 0.0, 0.0, 120.0, 5.0, 5),
('Barrera Eléctrica', 'GOLPE_DIRECTO', 0.0, 0.0, 90.0, 10.0, 4),
('Muro Gélido', 'GOLPE_DIRECTO', 0.0, 0.0, 110.0, 0.0, 5),
('Marea Protectora', 'GOLPE_DIRECTO', 0.0, 0.0, 90.0, 15.0, 5),
('Muro de Rocas', 'GOLPE_DIRECTO', 0.0, 0.0, 75.0, 5.0, 4),
('Guardia Glacial', 'GOLPE_DIRECTO', 0.0, 0.0, 75.0, 10.0, 4),
('Defensa Ígnea', 'GOLPE_DIRECTO', 0.0, 0.0, 65.0, 15.0, 4),
('Escudo Voltio', 'GOLPE_DIRECTO', 0.0, 0.0, 80.0, 0.0, 4),
('Manto Ígneo', 'GOLPE_DIRECTO', 0.0, 0.0, 100.0, 5.0, 5),
('Coraza de Agua', 'GOLPE_DIRECTO', 0.0, 0.0, 110.0, 0.0, 5),
('Barrera Energética', 'GOLPE_DIRECTO', 0.0, 0.0, 90.0, 0.0, 4),
('Escama Dragón', 'GOLPE_DIRECTO', 0.0, 0.0, 85.0, 10.0, 4),
('Barrera Ígnea', 'GOLPE_DIRECTO', 0.0, 0.0, 60.0, 20.0, 4),
('Cruz Guardiana', 'GOLPE_DIRECTO', 0.0, 0.0, 80.0, 0.0, 4),
('Bote Evasivo', 'GOLPE_DIRECTO', 0.0, 0.0, 85.0, 0.0, 4),
('Fortaleza Rocosa', 'GOLPE_DIRECTO', 0.0, 0.0, 75.0, 15.0, 4),
('Burbuja Protectora', 'GOLPE_DIRECTO', 0.0, 0.0, 65.0, 10.0, 3),
('Manto Umbrío', 'GOLPE_DIRECTO', 0.0, 0.0, 60.0, 0.0, 3),
('Esfera Guardiana', 'GOLPE_DIRECTO', 0.0, 0.0, 80.0, 0.0, 4),
('Foco Protector', 'GOLPE_DIRECTO', 0.0, 0.0, 95.0, 5.0, 4);

-- ==========================================
-- 6.3 10 ATAQUES DE SUBIDA DE STAT
-- ==========================================
-- 5 Enfocados en Ataque
INSERT IGNORE INTO ataque (nombre, modo, ataque_valor, ataque_resquicio, defensa_valor, defensa_resquicio, coste_estamina) VALUES
('Danza Espada', 'SUBIDA_STAT', 2.0, 0.0, 0.0, 0.0, 10),
('Meditación', 'SUBIDA_STAT', 1.0, 0.0, 0.0, 0.0, 5),
('Grito de Guerra', 'SUBIDA_STAT', 1.0, 0.0, 0.0, 0.0, 5),
('Afilado', 'SUBIDA_STAT', 1.0, 0.0, 0.0, 0.0, 5),
('Fuerza Bruta', 'SUBIDA_STAT', 2.0, 0.0, 0.0, 0.0, 10);

-- 5 Enfocados en Defensa
INSERT IGNORE INTO ataque (nombre, modo, ataque_valor, ataque_resquicio, defensa_valor, defensa_resquicio, coste_estamina) VALUES
('Defensa Férrea', 'SUBIDA_STAT', 0.0, 0.0, 2.0, 0.0, 10),
('Amnesia', 'SUBIDA_STAT', 0.0, 0.0, 2.0, 0.0, 10),
('Armadura Ácida', 'SUBIDA_STAT', 0.0, 0.0, 2.0, 0.0, 10),
('Refugio', 'SUBIDA_STAT', 0.0, 0.0, 1.0, 0.0, 5),
('Pantalla de Humo', 'SUBIDA_STAT', 0.0, 0.0, 1.0, 0.0, 5);

-- ==========================================
-- 7. CRIATURAS (Tablas Criatura y criatura_ataque)
-- ==========================================
INSERT IGNORE INTO criatura (id, nombre, tipo_id, nivel_ataque, nivel_defensa, vida, url_img, valor, posicion) VALUES
-- ============ YA EXISTENTES (sin tocar) ============
(1,  'Exodias',     1, 999, 999, 9999, 'exodias-cabeza.webp', 999, 'ATAQUE'),
(2,  'Franchu',     5,  85,  40,  100, 'franchu.webp',        150, 'ATAQUE'),
(3,  'Jaimito',     4,  10,  95,   50, 'jaimito.webp',         10, 'ATAQUE'),
(4,  'Maria',       3,   5,  99,  420, 'maria.webp',          420, 'ATAQUE'),
(5,  'M.Rajoy',     2,  50,  50,   77, 'rajoy.webp',          100, 'ATAQUE'),

-- ============ NUEVAS (11) ============
-- Woke (tipo 4)
(6,  'P.Sánchez',   4,  72,  88,  200, 'sanchez.webp',        300, 'ATAQUE'),
(7,  'Zapatero',    4,  25,  95,  160, 'zapatero.webp',       120, 'ATAQUE'),
(9,  'P.Iglesias',  4,  90,  48,  120, 'iglesias.webp',       180, 'ATAQUE'),
(15, 'Rufián',      4,  85,  42,  105, 'rufian.webp',         150, 'ATAQUE'),

-- Racista (tipo 5)
(8,  'Aznar',       5,  96,  45,  130, 'aznar.webp',          200, 'ATAQUE'),
(10, 'Abascal',     5, 100,  30,  110, 'abascal.webp',        220, 'ATAQUE'),
(12, 'Ayuso',       5,  94,  52,  140, 'ayuso.webp',          210, 'ATAQUE'),
(16, 'Aguirre',     5,  48,  94,  230, 'aguirre.webp',        230, 'ATAQUE'),

-- Planta (tipo 2)
(13, 'Yolanda',     2,  32,  90,  190, 'yolanda.webp',        170, 'ATAQUE'),

-- Agua (tipo 3)
(11, 'Feijóo',      3,  78,  82,  220, 'feijoo.webp',         260, 'ATAQUE'),
(14, 'Puigdemont',  3,  58,  78,  150, 'puigdemont.webp',     190, 'ATAQUE');

-- Exodias: débil, medio, fuerte
INSERT IGNORE INTO criatura_ataque (criatura_id, ataque_id)
SELECT 1, id FROM Ataque WHERE nombre = 'Placaje'
UNION ALL
SELECT 1, id FROM Ataque WHERE nombre = 'Mordisco'
UNION ALL
SELECT 1, id FROM Ataque WHERE nombre = 'Terremoto';

-- Franchu: débil, medio, fuerte
INSERT IGNORE INTO criatura_ataque (criatura_id, ataque_id)
SELECT 2, id FROM Ataque WHERE nombre = 'Ascuas'
UNION ALL
SELECT 2, id FROM Ataque WHERE nombre = 'Hoja Afilada'
UNION ALL
SELECT 2, id FROM Ataque WHERE nombre = 'Lanzallamas';

-- Jaimito: débil, medio, fuerte
INSERT IGNORE INTO criatura_ataque (criatura_id, ataque_id)
SELECT 3, id FROM Ataque WHERE nombre = 'Picotazo'
UNION ALL
SELECT 3, id FROM Ataque WHERE nombre = 'Golpe Aéreo'
UNION ALL
SELECT 3, id FROM Ataque WHERE nombre = 'Bola Sombra';

-- Maria: débil, medio, fuerte
INSERT IGNORE INTO criatura_ataque (criatura_id, ataque_id)
SELECT 4, id FROM Ataque WHERE nombre = 'Burbuja'
UNION ALL
SELECT 4, id FROM Ataque WHERE nombre = 'Viento Helado'
UNION ALL
SELECT 4, id FROM Ataque WHERE nombre = 'Psíquico';

-- M.Rajoy: débil, medio, fuerte
INSERT IGNORE INTO criatura_ataque (criatura_id, ataque_id)
SELECT 5, id FROM Ataque WHERE nombre = 'Latigazo'
UNION ALL
SELECT 5, id FROM Ataque WHERE nombre = 'Chispazo'
UNION ALL
SELECT 5, id FROM Ataque WHERE nombre = 'Roca Afilada';

-- -- 7. MAZO-CRIATURA (Tabla mazo_criatura)
-- INSERT INTO mazo_criatura (mazo_id, criatura_id) VALUES
-- (1, 1),
-- (1, 2),
-- (1, 3),
-- (2, 4),
-- (2, 5);

-- -- 8. PARTIDA DE EJEMPLO (Tabla Partida)
-- INSERT INTO Partida (id, mazo_local_id, mazo_visitante_id, resultado, tipo_partida_id, rondas, rondas_empatadas, marc_local, marc_visitante) VALUES
-- (1, 1, 2, 'VICTORIA', 2, 5, 1, 3, 2);
