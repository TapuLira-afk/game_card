CREATE DATABASE IF NOT EXISTS card_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE card_db;

-- TABLAS INDEPENDIENTES
CREATE TABLE Tipo (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    url_img VARCHAR(255)
);

CREATE TABLE Ataque (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    ataque_valor DOUBLE,
    ataque_resquicio DOUBLE,
    defensa_valor DOUBLE,
    defensa_resquicio DOUBLE
);

CREATE TABLE TipoPartida (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    rondas BIGINT NOT NULL
);

CREATE TABLE ReglasMazo (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    cartas_distintas BIGINT NOT NULL,
    coste_total BIGINT NOT NULL,
    element_critura BIGINT NOT NULL,
    estamina BIGINT NOT NULL
);

-- TABLAS CON DEPENDENCIAS
CREATE TABLE Criatura (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    tipo_id BIGINT,
    nivel_ataque INT NOT NULL,
    nivel_defensa INT NOT NULL,
    vida VARCHAR(255) NOT NULL,
    url_img VARCHAR(255),
    valor BIGINT NOT NULL,
    velocidad BIGINT NOT NULL,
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

-- TABLAS INTERMEDIAS (Join Tables generadas por tus @ManyToMany)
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

-- Tabla intermedia exacta que definiste en tu @JoinTable
CREATE TABLE criatura_ataque (
    criatura_id BIGINT NOT NULL,
    ataque_id BIGINT NOT NULL,
    PRIMARY KEY (criatura_id, ataque_id),
    FOREIGN KEY (criatura_id) REFERENCES Criatura(id),
    FOREIGN KEY (ataque_id) REFERENCES Ataque(id)
);

-- Tabla intermedia generada por el @ManyToMany en Mazo (equipo)
CREATE TABLE mazo_criatura (
    mazo_id BIGINT NOT NULL,
    criatura_id BIGINT NOT NULL,
    PRIMARY KEY (mazo_id, criatura_id),
    FOREIGN KEY (mazo_id) REFERENCES Mazo(id),
    FOREIGN KEY (criatura_id) REFERENCES Criatura(id)
);