CREATE DATABASE IF NOT EXISTS card_game
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE card_game;

GRANT ALL PRIVILEGES ON card_game.* TO 'lira'@'%';
FLUSH PRIVILEGES;
-- ========================================
-- (0) Borrado limpio
-- ============================================================
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS ronda_baraja_visitante;
DROP TABLE IF EXISTS ronda_baraja_local;
DROP TABLE IF EXISTS ronda_tablero_visitante;
DROP TABLE IF EXISTS ronda_tablero_local;
DROP TABLE IF EXISTS rondas;
DROP TABLE IF EXISTS partida;
DROP TABLE IF EXISTS mazo_criatura;
DROP TABLE IF EXISTS criatura;
DROP TABLE IF EXISTS mazo;
DROP TABLE IF EXISTS reglas_elementos;
DROP TABLE IF EXISTS reglas;
DROP TABLE IF EXISTS tipo_debilidades;
DROP TABLE IF EXISTS tipo_efectividades;
DROP TABLE IF EXISTS tipo;
DROP TABLE IF EXISTS historial_partida;

SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------
-- TIPO
-- ---------------------------------------------------------------
CREATE TABLE tipo (
    id      BIGINT       NOT NULL AUTO_INCREMENT,
    nombre  VARCHAR(255) NOT NULL,
    url_img VARCHAR(255) NULL,
    estilo  VARCHAR(255) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE tipo_debilidades (
    tipo_id      BIGINT NOT NULL,
    debilidad_id BIGINT NOT NULL,
    PRIMARY KEY (tipo_id, debilidad_id),
    CONSTRAINT fk_tipo_deb_tipo      FOREIGN KEY (tipo_id)      REFERENCES tipo (id) ON DELETE CASCADE,
    CONSTRAINT fk_tipo_deb_debilidad FOREIGN KEY (debilidad_id) REFERENCES tipo (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE tipo_efectividades (
    tipo_id        BIGINT NOT NULL,
    efectividad_id BIGINT NOT NULL,
    PRIMARY KEY (tipo_id, efectividad_id),
    CONSTRAINT fk_tipo_efe_tipo    FOREIGN KEY (tipo_id)        REFERENCES tipo (id) ON DELETE CASCADE,
    CONSTRAINT fk_tipo_efe_efectiv FOREIGN KEY (efectividad_id) REFERENCES tipo (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE reglas (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    nombre           VARCHAR(255) NOT NULL,
    cartas_distintas BIGINT       NOT NULL,
    coste_total      BIGINT       NOT NULL,
    rondas           BIGINT       NOT NULL,
    numero_cartas    BIGINT       NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_reglas_nombre (nombre)
) ENGINE=InnoDB;

CREATE TABLE reglas_elementos (
    reglas_id BIGINT NOT NULL,
    tipo_id   BIGINT NOT NULL,
    numero    INT    NOT NULL,
    PRIMARY KEY (reglas_id, tipo_id),
    CONSTRAINT fk_reglas_elem_reglas FOREIGN KEY (reglas_id) REFERENCES reglas (id) ON DELETE CASCADE,
    CONSTRAINT fk_reglas_elem_tipo   FOREIGN KEY (tipo_id)   REFERENCES tipo (id)
) ENGINE=InnoDB;

CREATE TABLE mazo (
    id        BIGINT       NOT NULL AUTO_INCREMENT,
    nombre    VARCHAR(255) NOT NULL,
    reglas_id BIGINT       NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_mazo_reglas FOREIGN KEY (reglas_id) REFERENCES reglas (id)
) ENGINE=InnoDB;

CREATE TABLE historial_partida (
    id                     BIGINT       NOT NULL AUTO_INCREMENT,
    fecha                  DATETIME(6)  NOT NULL,
    alias                  VARCHAR(50)  NOT NULL,
    alias_bot              VARCHAR(50)  NOT NULL,
    nombre_mazo_local      VARCHAR(100) NOT NULL,
    nombre_mazo_visitante  VARCHAR(100) NOT NULL,
    rondas_totales         BIGINT       NOT NULL,
    marc_local             BIGINT       NOT NULL,
    marc_visitante         BIGINT       NOT NULL,
    rondas_empatadas       BIGINT       NOT NULL,
    resultado              VARCHAR(30)  NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE criatura (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    nombre        VARCHAR(100) NOT NULL,
    tipo_id       BIGINT       NOT NULL,
    nivel_ataque  INT          NOT NULL,
    nivel_defensa INT          NOT NULL,
    vida          BIGINT       NOT NULL,
    url_img       VARCHAR(255) NULL,
    valor         BIGINT       NOT NULL,
    posicion      VARCHAR(20)  NULL,
    vida_inicial  BIGINT       NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_criatura_nombre (nombre),
    CONSTRAINT fk_criatura_tipo FOREIGN KEY (tipo_id) REFERENCES tipo (id)
) ENGINE=InnoDB;

CREATE TABLE mazo_criatura (
    mazo_id     BIGINT NOT NULL,
    criatura_id BIGINT NOT NULL,
    PRIMARY KEY (mazo_id, criatura_id),
    CONSTRAINT fk_mc_mazo     FOREIGN KEY (mazo_id)     REFERENCES mazo (id)     ON DELETE CASCADE,
    CONSTRAINT fk_mc_criatura FOREIGN KEY (criatura_id) REFERENCES criatura (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE partida (
    id                BIGINT      NOT NULL AUTO_INCREMENT,
    alias_local       VARCHAR(50) NOT NULL,
    alias_visitante   VARCHAR(50) NOT NULL,
    mazo_local_id     BIGINT      NOT NULL,
    mazo_visitante_id BIGINT      NOT NULL,
    resultado         VARCHAR(30) NULL,
    rondas_empatadas  BIGINT      NOT NULL DEFAULT 0,
    marc_local        BIGINT      NOT NULL DEFAULT 0,
    marc_visitante    BIGINT      NOT NULL DEFAULT 0,
    reglas_id         BIGINT      NULL,
    fecha             DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_partida_mazo_local     FOREIGN KEY (mazo_local_id)     REFERENCES mazo (id),
    CONSTRAINT fk_partida_mazo_visitante FOREIGN KEY (mazo_visitante_id) REFERENCES mazo (id),
    CONSTRAINT fk_partida_reglas         FOREIGN KEY (reglas_id)         REFERENCES reglas (id)
) ENGINE=InnoDB;

CREATE TABLE rondas (
    id                                 BIGINT NOT NULL AUTO_INCREMENT,
    numero_ronda                       INT    NOT NULL,
    partida_id                         BIGINT NOT NULL,
    marc_local                         INT    NOT NULL DEFAULT 0,
    marc_visitante                     INT    NOT NULL DEFAULT 0,
    criatura_seleccionada_local_id     BIGINT NULL,
    criatura_seleccionada_visitante_id BIGINT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_rondas_partida_numero (partida_id, numero_ronda),
    CONSTRAINT fk_rondas_partida           FOREIGN KEY (partida_id)                         REFERENCES partida (id) ON DELETE CASCADE,
    CONSTRAINT fk_rondas_cri_sel_local     FOREIGN KEY (criatura_seleccionada_local_id)     REFERENCES criatura (id),
    CONSTRAINT fk_rondas_cri_sel_visitante FOREIGN KEY (criatura_seleccionada_visitante_id) REFERENCES criatura (id)
) ENGINE=InnoDB;

CREATE TABLE ronda_tablero_local (
    ronda_id    BIGINT NOT NULL,
    criatura_id BIGINT NOT NULL,
    PRIMARY KEY (ronda_id, criatura_id),
    CONSTRAINT fk_rtl_ronda    FOREIGN KEY (ronda_id)    REFERENCES rondas (id)   ON DELETE CASCADE,
    CONSTRAINT fk_rtl_criatura FOREIGN KEY (criatura_id) REFERENCES criatura (id)
) ENGINE=InnoDB;

CREATE TABLE ronda_tablero_visitante (
    ronda_id    BIGINT NOT NULL,
    criatura_id BIGINT NOT NULL,
    PRIMARY KEY (ronda_id, criatura_id),
    CONSTRAINT fk_rtv_ronda    FOREIGN KEY (ronda_id)    REFERENCES rondas (id)   ON DELETE CASCADE,
    CONSTRAINT fk_rtv_criatura FOREIGN KEY (criatura_id) REFERENCES criatura (id)
) ENGINE=InnoDB;

CREATE TABLE ronda_baraja_local (
    ronda_id    BIGINT NOT NULL,
    criatura_id BIGINT NOT NULL,
    PRIMARY KEY (ronda_id, criatura_id),
    CONSTRAINT fk_rbl_ronda    FOREIGN KEY (ronda_id)    REFERENCES rondas (id)   ON DELETE CASCADE,
    CONSTRAINT fk_rbl_criatura FOREIGN KEY (criatura_id) REFERENCES criatura (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE ronda_baraja_visitante (
    ronda_id    BIGINT NOT NULL,
    criatura_id BIGINT NOT NULL,
    PRIMARY KEY (ronda_id, criatura_id),
    CONSTRAINT fk_rbv_ronda    FOREIGN KEY (ronda_id)    REFERENCES rondas (id)   ON DELETE CASCADE,
    CONSTRAINT fk_rbv_criatura FOREIGN KEY (criatura_id) REFERENCES criatura (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- DATOS SEMILLA
-- ============================================================
INSERT IGNORE INTO tipo (id, nombre, url_img, estilo) VALUES
(1, 'Fuego',   './static/img/tipos/fuego.webp',  'es-fuego'),
(2, 'Planta',  './static/img/tipos/planta.webp', 'es-planta'),
(3, 'Agua',    './static/img/tipos/agua.webp',   'es-agua'),
(4, 'Woke',    './static/img/tipos/chuche.webp', 'es-woke'),
(5, 'Racista', './static/img/tipos/lodo.webp',   'es-racista');

INSERT IGNORE INTO tipo_efectividades (tipo_id, efectividad_id) VALUES
(1,2),(2,3),(3,1),(4,5),(5,1),(5,2),(5,3);

INSERT IGNORE INTO tipo_debilidades (tipo_id, debilidad_id) VALUES
(1,3),(1,5),(2,1),(2,5),(3,2),(3,5),(5,4);

-- Bloque 1: criaturas 1-16
INSERT IGNORE INTO criatura
    (id, nombre, tipo_id, nivel_ataque, nivel_defensa, vida, vida_inicial, url_img, valor, posicion)
VALUES
(1,  'Exodias',     1, 10, 10, 10, 10, 'exodias-cabeza.webp', 10, 'ATAQUE'),
(2,  'Franchu',     5,  9,  4,  2,  2, 'franchu.webp',        5, 'ATAQUE'),
(3,  'Jaimito',     4,  1, 10,  2,  2, 'jaimito.webp',        4, 'ATAQUE'),
(4,  'Maria',       3,  1, 10, 10, 10, 'maria.webp',          7, 'ATAQUE'),
(5,  'M.Rajoy',     2,  5,  5,  2,  2, 'rajoy.webp',          4, 'ATAQUE'),
(6,  'P.Sánchez',   4,  7,  9,  5,  5, 'sanchez.webp',        7, 'ATAQUE'),
(7,  'Zapatero',    4,  3, 10,  4,  4, 'zapatero.webp',       6, 'ATAQUE'),
(9,  'P.Iglesias',  4,  9,  5,  3,  3, 'iglesias.webp',       6, 'ATAQUE'),
(15, 'Rufián',      4,  9,  4,  3,  3, 'rufian.webp',         5, 'ATAQUE'),
(8,  'Aznar',       5, 10,  5,  3,  3, 'aznar.webp',          6, 'ATAQUE'),
(10, 'Abascal',     5, 10,  3,  3,  3, 'abascal.webp',        5, 'ATAQUE'),
(12, 'Ayuso',       5,  9,  5,  3,  3, 'ayuso.webp',          6, 'ATAQUE'),
(16, 'Aguirre',     5,  5,  9,  6,  6, 'aguirre.webp',        7, 'ATAQUE'),
(13, 'Yolanda',     2,  3,  9,  5,  5, 'yolanda.webp',        6, 'ATAQUE'),
(11, 'Feijóo',      3,  8,  8,  5,  5, 'feijoo.webp',         7, 'ATAQUE'),
(14, 'Puigdemont',  3,  6,  8,  4,  4, 'puigdemont.webp',     6, 'ATAQUE');

-- Bloque 2: criaturas 17-31
INSERT IGNORE INTO criatura
    (id, nombre, tipo_id, nivel_ataque, nivel_defensa, vida, vida_inicial, url_img, valor, posicion)
VALUES
(17, 'A.Rivera',    1, 7, 5, 4, 4, 'rivera.webp',      5, 'ATAQUE'),
(18, 'P.Casado',    1, 8, 4, 3, 3, 'casado.webp',      5, 'ATAQUE'),
(19, 'I.Arrimadas', 1, 6, 4, 5, 5, 'arrimadas.webp',   5, 'ATAQUE'),
(20, 'A.Guerra',    1, 9, 6, 5, 5, 'guerra.webp',      7, 'ATAQUE'),
(21, 'I.Montero',   1, 7, 3, 4, 4, 'montero.webp',     5, 'ATAQUE'),
(22, 'Í.Errejón',   2, 6, 5, 4, 4, 'errejon.webp',     5, 'ATAQUE'),
(23, 'A.Colau',     2, 5, 6, 6, 6, 'colau.webp',       6, 'ATAQUE'),
(24, 'M.García',    2, 4, 7, 5, 5, 'mgarcia.webp',     5, 'ATAQUE'),
(25, 'C.Calvo',     2, 3, 8, 6, 6, 'calvo.webp',       6, 'ATAQUE'),
(26, 'A.Suárez',    2, 5, 9, 8, 8, 'suarez.webp',      7, 'ATAQUE'),
(27, 'F.González',  3, 6, 9, 7, 7, 'gonzalez.webp',    7, 'ATAQUE'),
(28, 'Revilla',     3, 4, 7, 8, 8, 'revilla.webp',     6, 'ATAQUE'),
(29, 'J.Borrell',   3, 8, 6, 5, 5, 'borrell.webp',     6, 'ATAQUE'),
(30, 'García-Page', 3, 6, 7, 5, 5, 'garcia-page.webp', 6, 'ATAQUE'),
(31, 'J.Moreno',    3, 4, 8, 6, 6, 'moreno.webp',      6, 'ATAQUE');

-- Bloque 3: criaturas 32-41
INSERT IGNORE INTO criatura
    (id, nombre, tipo_id, nivel_ataque, nivel_defensa, vida, vida_inicial, url_img, valor, posicion)
VALUES
(32, 'Alcalde Gominola',  4, 6, 4, 4, 4, 'alcalde-gominola.webp',  5, 'ATAQUE'),
(33, 'Senadora Piruleta', 4, 8, 3, 3, 3, 'senadora-piruleta.webp', 5, 'ATAQUE'),
(34, 'Concejal Regaliz',  4, 4, 8, 7, 7, 'concejal-regaliz.webp',  6, 'ATAQUE'),
(35, 'Ministro Chicle',   4, 7, 6, 5, 5, 'ministro-chicle.webp',   6, 'ATAQUE'),
(36, 'Portavoz Algodón',  4, 3, 7, 6, 6, 'portavoz-algodon.webp',  5, 'ATAQUE'),
(37, 'Barón del Cenagal', 5, 6, 9, 7, 7, 'baron-cenagal.webp',     7, 'ATAQUE'),
(38, 'Diputado Fango',    5, 5, 5, 5, 5, 'diputado-fango.webp',    5, 'ATAQUE'),
(39, 'Senador Pantano',   5, 8, 3, 4, 4, 'senador-pantano.webp',   5, 'ATAQUE'),
(40, 'Alcalde Barro',     5, 4, 8, 5, 5, 'alcalde-barro.webp',     6, 'ATAQUE'),
(41, 'Delegado Lodazal',  5, 9, 4, 4, 4, 'delegado-lodazal.webp',  6, 'ATAQUE');

-- Bloque 4: criaturas 42-66 (todas 1/1/1 → media 1)
INSERT IGNORE INTO criatura
    (id, nombre, tipo_id, nivel_ataque, nivel_defensa, vida, vida_inicial, url_img, valor, posicion)
VALUES
(42, 'Larva Ígnea',      1, 1, 1, 1, 1, 'larva-ignea.webp',      1, 'ATAQUE'),
(47, 'Chispa Errante',   1, 1, 1, 1, 1, 'chispa-errante.webp',   1, 'ATAQUE'),
(48, 'Ascua Fría',       1, 1, 1, 1, 1, 'ascua-fria.webp',       1, 'ATAQUE'),
(49, 'Pavesa Triste',    1, 1, 1, 1, 1, 'pavesa-triste.webp',    1, 'ATAQUE'),
(50, 'Brasa Apagada',    1, 1, 1, 1, 1, 'brasa-apagada.webp',    1, 'ATAQUE'),
(43, 'Brote Mustio',     2, 1, 1, 1, 1, 'brote-mustio.webp',     1, 'ATAQUE'),
(51, 'Semilla Yerma',    2, 1, 1, 1, 1, 'semilla-yerma.webp',    1, 'ATAQUE'),
(52, 'Hoja Marchita',    2, 1, 1, 1, 1, 'hoja-marchita.webp',    1, 'ATAQUE'),
(53, 'Raíz Podrida',     2, 1, 1, 1, 1, 'raiz-podrida.webp',     1, 'ATAQUE'),
(54, 'Espina Rota',      2, 1, 1, 1, 1, 'espina-rota.webp',      1, 'ATAQUE'),
(44, 'Gota Frágil',      3, 1, 1, 1, 1, 'gota-fragil.webp',      1, 'ATAQUE'),
(55, 'Charco Turbio',    3, 1, 1, 1, 1, 'charco-turbio.webp',    1, 'ATAQUE'),
(56, 'Rocío Amargo',     3, 1, 1, 1, 1, 'rocio-amargo.webp',     1, 'ATAQUE'),
(57, 'Ola Diminuta',     3, 1, 1, 1, 1, 'ola-diminuta.webp',     1, 'ATAQUE'),
(58, 'Burbuja Hueca',    3, 1, 1, 1, 1, 'burbuja-hueca.webp',    1, 'ATAQUE'),
(45, 'Chuche Rancia',    4, 1, 1, 1, 1, 'chuche-rancia.webp',    1, 'ATAQUE'),
(59, 'Caramelo Rancio',  4, 1, 1, 1, 1, 'caramelo-rancio.webp',  1, 'ATAQUE'),
(60, 'Piruleta Mohosa',  4, 1, 1, 1, 1, 'piruleta-mohosa.webp',  1, 'ATAQUE'),
(61, 'Chicle Usado',     4, 1, 1, 1, 1, 'chicle-usado.webp',     1, 'ATAQUE'),
(62, 'Regaliz Marchito', 4, 1, 1, 1, 1, 'regaliz-marchito.webp', 1, 'ATAQUE'),
(46, 'Motita de Lodo',   5, 1, 1, 1, 1, 'motita-lodo.webp',      1, 'ATAQUE'),
(63, 'Terrón Sucio',     5, 1, 1, 1, 1, 'terron-sucio.webp',     1, 'ATAQUE'),
(64, 'Limo Estancado',   5, 1, 1, 1, 1, 'limo-estancado.webp',   1, 'ATAQUE'),
(65, 'Fango Seco',       5, 1, 1, 1, 1, 'fango-seco.webp',       1, 'ATAQUE'),
(66, 'Cieno Pálido',     5, 1, 1, 1, 1, 'cieno-palido.webp',     1, 'ATAQUE');