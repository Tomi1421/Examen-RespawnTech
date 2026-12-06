-- =====================================================================
-- RespawnTech - Base de datos (MySQL 8 / MariaDB de XAMPP)
-- Crea la base de datos RespawnTech, sus tablas y los datos iniciales.
-- Ejecuta el script completo. No lo modifiques.
-- ATENCIÓN: si la base RespawnTech ya existe, se elimina y se vuelve a crear.
-- =====================================================================

SET NAMES utf8mb4;

DROP DATABASE IF EXISTS RespawnTech;
CREATE DATABASE RespawnTech CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE RespawnTech;

-- Catálogo de tipos de equipo
CREATE TABLE tipo_equipo (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_tipo_equipo PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_equipo_descripcion UNIQUE (descripcion)
);

-- Clientes del taller.
-- El RUT lleva guion y dígito verificador (ej: 20556771-2);
-- el teléfono tiene exactamente 9 dígitos.
CREATE TABLE cliente (
    rut              VARCHAR(10)   NOT NULL,
    nombre_completo  VARCHAR(100)  NOT NULL,
    telefono         CHAR(9)       NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut),
    CONSTRAINT ck_cliente_rut CHECK (rut REGEXP '^[0-9]{7,8}-[0-9K]$'),
    CONSTRAINT ck_cliente_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
);

-- Equipos ingresados al taller.
-- El código tiene el formato XX-0000 (CO, PC o CT según el tipo) y no se repite.
-- generacion y almacenamiento se usan solo para Consola;
-- potencia_fuente y refrigeracion, solo para PC Gamer;
-- conectividad y botones_danados, solo para Control.
CREATE TABLE equipo (
    codigo           CHAR(7)       NOT NULL,
    rut_cliente      VARCHAR(10)   NOT NULL,
    tipo             VARCHAR(20)   NOT NULL,
    marca            VARCHAR(50)   NOT NULL,
    modelo           VARCHAR(50)   NOT NULL,
    annio_compra     INT           NOT NULL,
    falla_reportada  VARCHAR(30)   NOT NULL,
    estado           VARCHAR(20)   NOT NULL DEFAULT 'Ingresado',
    generacion       VARCHAR(10)   NULL,
    almacenamiento   INT           NULL,
    potencia_fuente  INT           NULL,
    refrigeracion    VARCHAR(10)   NULL,
    conectividad     VARCHAR(15)   NULL,
    botones_danados  INT           NULL,
    CONSTRAINT pk_equipo PRIMARY KEY (codigo),
    CONSTRAINT fk_equipo_cliente FOREIGN KEY (rut_cliente)
        REFERENCES cliente (rut),
    CONSTRAINT fk_equipo_tipo FOREIGN KEY (tipo)
        REFERENCES tipo_equipo (descripcion),
    CONSTRAINT ck_equipo_annio CHECK (annio_compra BETWEEN 2015 AND 2026),
    CONSTRAINT ck_equipo_falla CHECK (falla_reportada IN
        ('Encendido', 'Sobrecalentamiento', 'Limpieza', 'Conector')),
    CONSTRAINT ck_equipo_estado CHECK (estado IN
        ('Ingresado', 'En diagnóstico', 'En reparación', 'Listo', 'Entregado')),
    CONSTRAINT ck_equipo_consola CHECK (tipo <> 'Consola' OR (
        codigo REGEXP '^CO-[0-9]{4}$'
        AND generacion IN ('Octava', 'Novena')
        AND almacenamiento IS NOT NULL AND almacenamiento BETWEEN 500 AND 4000
        AND potencia_fuente IS NULL AND refrigeracion IS NULL
        AND conectividad IS NULL AND botones_danados IS NULL)),
    CONSTRAINT ck_equipo_pc CHECK (tipo <> 'PC Gamer' OR (
        codigo REGEXP '^PC-[0-9]{4}$'
        AND potencia_fuente IS NOT NULL AND potencia_fuente BETWEEN 450 AND 1600
        AND refrigeracion IN ('Aire', 'Líquida')
        AND generacion IS NULL AND almacenamiento IS NULL
        AND conectividad IS NULL AND botones_danados IS NULL)),
    CONSTRAINT ck_equipo_control CHECK (tipo <> 'Control' OR (
        codigo REGEXP '^CT-[0-9]{4}$'
        AND conectividad IN ('Cableado', 'Inalámbrico')
        AND botones_danados IS NOT NULL AND botones_danados BETWEEN 0 AND 16
        AND generacion IS NULL AND almacenamiento IS NULL
        AND potencia_fuente IS NULL AND refrigeracion IS NULL)),
    INDEX ix_equipo_tipo_estado (tipo, estado)
);

-- Datos iniciales
INSERT INTO tipo_equipo (id_tipo, descripcion) VALUES (1, 'Consola');
INSERT INTO tipo_equipo (id_tipo, descripcion) VALUES (2, 'PC Gamer');
INSERT INTO tipo_equipo (id_tipo, descripcion) VALUES (3, 'Control');

INSERT INTO cliente (rut, nombre_completo, telefono)
    VALUES ('20556771-2', 'Tomás Araya Pérez', '912345678');
INSERT INTO cliente (rut, nombre_completo, telefono)
    VALUES ('19876543-K', 'Juan Soto', '987654321');
INSERT INTO cliente (rut, nombre_completo, telefono)
    VALUES ('18123456-7', 'Victor Peredo Jara', '955551234');

INSERT INTO equipo (codigo, rut_cliente, tipo, marca, modelo, annio_compra, falla_reportada, estado,
                    generacion, almacenamiento, potencia_fuente, refrigeracion, conectividad, botones_danados)
    VALUES ('CO-0001', '20556771-2', 'Consola', 'Sony', 'PlayStation 5', 2022, 'Sobrecalentamiento', 'Ingresado',
            'Novena', 1000, NULL, NULL, NULL, NULL);
INSERT INTO equipo (codigo, rut_cliente, tipo, marca, modelo, annio_compra, falla_reportada, estado,
                    generacion, almacenamiento, potencia_fuente, refrigeracion, conectividad, botones_danados)
    VALUES ('CO-0002', '18123456-7', 'Consola', 'Nintendo', 'Switch', 2019, 'Conector', 'Entregado',
            'Octava', 500, NULL, NULL, NULL, NULL);
INSERT INTO equipo (codigo, rut_cliente, tipo, marca, modelo, annio_compra, falla_reportada, estado,
                    generacion, almacenamiento, potencia_fuente, refrigeracion, conectividad, botones_danados)
    VALUES ('PC-0001', '19876543-K', 'PC Gamer', 'Asus', 'ROG Strix', 2021, 'Encendido', 'En diagnóstico',
            NULL, NULL, 750, 'Líquida', NULL, NULL);
INSERT INTO equipo (codigo, rut_cliente, tipo, marca, modelo, annio_compra, falla_reportada, estado,
                    generacion, almacenamiento, potencia_fuente, refrigeracion, conectividad, botones_danados)
    VALUES ('CT-0001', '20556771-2', 'Control', 'Microsoft', 'Xbox Series', 2023, 'Conector', 'Listo',
            NULL, NULL, NULL, NULL, 'Inalámbrico', 2);
INSERT INTO equipo (codigo, rut_cliente, tipo, marca, modelo, annio_compra, falla_reportada, estado,
                    generacion, almacenamiento, potencia_fuente, refrigeracion, conectividad, botones_danados)
    VALUES ('CT-0002', '19876543-K', 'Control', 'Sony', 'DualShock 4', 2018, 'Limpieza', 'En reparación',
            NULL, NULL, NULL, NULL, 'Cableado', 0);
