-- =====================================================================
-- AcordeFino - Script de la base de datos (MySQL 8.0.16 o superior)
-- Ejecutar completo en MySQL Workbench o con:  mysql -u root -p < sql/acordefino.sql
-- ATENCIÓN: elimina y vuelve a crear la base de datos "acordefino".
-- =====================================================================
DROP DATABASE IF EXISTS acordefino;
CREATE DATABASE acordefino CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE acordefino;

-- ---------------------------------------------------------------------
-- Tablas de catálogo (listas cerradas)
-- ---------------------------------------------------------------------
CREATE TABLE tipo_instrumento (
    id_tipo   INT         NOT NULL,
    nombre    VARCHAR(20) NOT NULL,
    CONSTRAINT pk_tipo_instrumento PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_nombre UNIQUE (nombre)
);

CREATE TABLE estado_orden (
    id_estado INT         NOT NULL,
    nombre    VARCHAR(20) NOT NULL,
    CONSTRAINT pk_estado_orden PRIMARY KEY (id_estado),
    CONSTRAINT uq_estado_nombre UNIQUE (nombre)
);

-- ---------------------------------------------------------------------
-- Entidad relacionada: músico (propietario)
-- ---------------------------------------------------------------------
CREATE TABLE musico (
    rut             VARCHAR(10)  NOT NULL,          -- formato 12345678-5
    nombre_completo VARCHAR(100) NOT NULL,
    telefono        CHAR(9)      NOT NULL,
    CONSTRAINT pk_musico PRIMARY KEY (rut),
    CONSTRAINT ck_musico_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
);

-- ---------------------------------------------------------------------
-- Elemento principal: instrumento (datos comunes)
-- ---------------------------------------------------------------------
CREATE TABLE instrumento (
    id_instrumento   INT          NOT NULL AUTO_INCREMENT,
    codigo_orden     VARCHAR(10)  NOT NULL,          -- AF-XXX-000
    marca            VARCHAR(50)  NOT NULL,
    modelo           VARCHAR(50)  NOT NULL,
    anio_fabricacion INT          NOT NULL,
    id_estado        INT          NOT NULL DEFAULT 1,
    rut_musico       VARCHAR(10)  NOT NULL,
    id_tipo          INT          NOT NULL,
    CONSTRAINT pk_instrumento PRIMARY KEY (id_instrumento),
    CONSTRAINT uq_instrumento_codigo UNIQUE (codigo_orden),
    CONSTRAINT ck_instrumento_codigo CHECK (codigo_orden REGEXP '^AF-(GUI|VIO|SAX)-[0-9]{3}$'),
    CONSTRAINT ck_instrumento_anio CHECK (anio_fabricacion BETWEEN 1920 AND 2026),
    CONSTRAINT fk_instrumento_estado FOREIGN KEY (id_estado) REFERENCES estado_orden (id_estado),
    CONSTRAINT fk_instrumento_musico FOREIGN KEY (rut_musico) REFERENCES musico (rut)
        ON UPDATE CASCADE,
    CONSTRAINT fk_instrumento_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_instrumento (id_tipo)
);

-- ---------------------------------------------------------------------
-- Datos propios de cada tipo (especialización: una fila por instrumento)
-- ---------------------------------------------------------------------
CREATE TABLE guitarra (
    id_instrumento   INT         NOT NULL,
    tipo_guitarra    VARCHAR(20) NOT NULL,
    cantidad_cuerdas INT         NOT NULL,
    CONSTRAINT pk_guitarra PRIMARY KEY (id_instrumento),
    CONSTRAINT fk_guitarra_instrumento FOREIGN KEY (id_instrumento)
        REFERENCES instrumento (id_instrumento) ON DELETE CASCADE,
    CONSTRAINT ck_guitarra_tipo CHECK (tipo_guitarra IN ('Acústica', 'Eléctrica', 'Electroacústica')),
    CONSTRAINT ck_guitarra_cuerdas CHECK (cantidad_cuerdas BETWEEN 6 AND 12)
);

CREATE TABLE violin (
    id_instrumento    INT         NOT NULL,
    tamano_fraccional VARCHAR(3)  NOT NULL,
    madera_tapa       VARCHAR(10) NOT NULL,
    CONSTRAINT pk_violin PRIMARY KEY (id_instrumento),
    CONSTRAINT fk_violin_instrumento FOREIGN KEY (id_instrumento)
        REFERENCES instrumento (id_instrumento) ON DELETE CASCADE,
    CONSTRAINT ck_violin_tamano CHECK (tamano_fraccional IN ('1/4', '1/2', '3/4', '4/4')),
    CONSTRAINT ck_violin_madera CHECK (madera_tapa IN ('Abeto', 'Arce', 'Ébano'))
);

CREATE TABLE saxofon (
    id_instrumento INT         NOT NULL,
    afinacion      VARCHAR(10) NOT NULL,
    zapatillas     INT         NOT NULL,
    CONSTRAINT pk_saxofon PRIMARY KEY (id_instrumento),
    CONSTRAINT fk_saxofon_instrumento FOREIGN KEY (id_instrumento)
        REFERENCES instrumento (id_instrumento) ON DELETE CASCADE,
    CONSTRAINT ck_saxofon_afinacion CHECK (afinacion IN ('Alto', 'Tenor', 'Soprano', 'Barítono')),
    CONSTRAINT ck_saxofon_zapatillas CHECK (zapatillas BETWEEN 0 AND 25)
);

-- ---------------------------------------------------------------------
-- Datos iniciales de catálogo
-- ---------------------------------------------------------------------
INSERT INTO tipo_instrumento (id_tipo, nombre) VALUES (1, 'Guitarra'), (2, 'Violin'), (3, 'Saxofon');

INSERT INTO estado_orden (id_estado, nombre) VALUES
    (1, 'INGRESADO'), (2, 'EN_CALIBRACION'), (3, 'CONTROL_CALIDAD'), (4, 'ENTREGADO');

-- ---------------------------------------------------------------------
-- Datos ficticios de demostración
-- ---------------------------------------------------------------------
INSERT INTO musico (rut, nombre_completo, telefono) VALUES
    ('12345678-5', 'Camila Rojas Fuentes',  '912345678'),
    ('17654321-3', 'Matías Soto Herrera',   '987654321'),
    ('19876543-0', 'Valentina Muñoz Lagos', '956781234');

INSERT INTO instrumento (codigo_orden, marca, modelo, anio_fabricacion, id_estado, rut_musico, id_tipo) VALUES
    ('AF-GUI-001', 'Fender',    'Stratocaster', 2015, 1, '12345678-5', 1),
    ('AF-VIO-001', 'Stentor',   'Student II',   2018, 2, '17654321-3', 2),
    ('AF-SAX-001', 'Yamaha',    'YAS-280',      2012, 3, '19876543-0', 3),
    ('AF-GUI-002', 'Takamine',  'GD30',         2009, 4, '17654321-3', 1);

INSERT INTO guitarra (id_instrumento, tipo_guitarra, cantidad_cuerdas)
    SELECT id_instrumento, 'Eléctrica', 6 FROM instrumento WHERE codigo_orden = 'AF-GUI-001';
INSERT INTO guitarra (id_instrumento, tipo_guitarra, cantidad_cuerdas)
    SELECT id_instrumento, 'Acústica', 12 FROM instrumento WHERE codigo_orden = 'AF-GUI-002';
INSERT INTO violin (id_instrumento, tamano_fraccional, madera_tapa)
    SELECT id_instrumento, '4/4', 'Ébano' FROM instrumento WHERE codigo_orden = 'AF-VIO-001';
INSERT INTO saxofon (id_instrumento, afinacion, zapatillas)
    SELECT id_instrumento, 'Alto', 4 FROM instrumento WHERE codigo_orden = 'AF-SAX-001';
