-- =====================================================================
--  TALLER MECANICO - Script de creacion de la base de datos (MySQL)
--  Como usarlo: XAMPP > MySQL Start > phpMyAdmin > Importar > este archivo
--  OJO: borra la base taller_mecanico si ya existe y la crea de nuevo.
-- =====================================================================
SET NAMES utf8mb4; -- para que se guarden bien las tildes y la letra enie
DROP DATABASE IF EXISTS taller_mecanico;
CREATE DATABASE taller_mecanico CHARACTER SET utf8mb4;
USE taller_mecanico;

-- Duenos de los vehiculos
CREATE TABLE cliente (
    id_cliente INT AUTO_INCREMENT,
    rut        VARCHAR(12)  NOT NULL,
    nombre     VARCHAR(80)  NOT NULL,
    telefono   VARCHAR(15)  NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (id_cliente),
    CONSTRAINT uk_cliente_rut UNIQUE (rut)
) ENGINE = InnoDB;

-- Datos comunes a todos los vehiculos (clase abstracta Vehiculo)
CREATE TABLE vehiculo (
    id_vehiculo INT AUTO_INCREMENT,
    patente     VARCHAR(6)  NOT NULL,
    marca       VARCHAR(40) NOT NULL,
    modelo      VARCHAR(40) NOT NULL,
    anio        INT         NOT NULL,
    id_cliente  INT         NOT NULL,
    CONSTRAINT pk_vehiculo PRIMARY KEY (id_vehiculo),
    CONSTRAINT uk_vehiculo_patente UNIQUE (patente),
    CONSTRAINT fk_vehiculo_cliente FOREIGN KEY (id_cliente)
        REFERENCES cliente (id_cliente)
) ENGINE = InnoDB;

-- Una tabla por cada clase hija. Su PK es tambien FK hacia vehiculo.
CREATE TABLE auto (
    id_vehiculo    INT NOT NULL,
    numero_puertas INT NOT NULL,
    CONSTRAINT pk_auto PRIMARY KEY (id_vehiculo),
    CONSTRAINT fk_auto_vehiculo FOREIGN KEY (id_vehiculo)
        REFERENCES vehiculo (id_vehiculo) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE moto (
    id_vehiculo INT NOT NULL,
    cilindrada  INT NOT NULL,
    CONSTRAINT pk_moto PRIMARY KEY (id_vehiculo),
    CONSTRAINT fk_moto_vehiculo FOREIGN KEY (id_vehiculo)
        REFERENCES vehiculo (id_vehiculo) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE camioneta (
    id_vehiculo     INT NOT NULL,
    capacidad_carga INT NOT NULL,
    CONSTRAINT pk_camioneta PRIMARY KEY (id_vehiculo),
    CONSTRAINT fk_camioneta_vehiculo FOREIGN KEY (id_vehiculo)
        REFERENCES vehiculo (id_vehiculo) ON DELETE CASCADE
) ENGINE = InnoDB;

-- Trabajos que se hacen a un vehiculo.
-- El total NO se guarda porque se calcula (asi se respeta la 3FN).
CREATE TABLE orden_trabajo (
    id_orden    INT AUTO_INCREMENT,
    fecha       DATE         NOT NULL,
    descripcion VARCHAR(150) NOT NULL,
    costo_base  INT          NOT NULL,
    descuento   INT          NOT NULL DEFAULT 0,
    estado      VARCHAR(15)  NOT NULL DEFAULT 'PENDIENTE',
    id_vehiculo INT          NOT NULL,
    CONSTRAINT pk_orden PRIMARY KEY (id_orden),
    CONSTRAINT fk_orden_vehiculo FOREIGN KEY (id_vehiculo)
        REFERENCES vehiculo (id_vehiculo),
    CONSTRAINT ck_orden_costo CHECK (costo_base > 0),
    CONSTRAINT ck_orden_descuento CHECK (descuento BETWEEN 0 AND 50),
    CONSTRAINT ck_orden_estado CHECK (estado IN ('PENDIENTE', 'EN_PROCESO', 'ENTREGADA'))
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
--  Datos de prueba (personas ficticias)
-- ---------------------------------------------------------------------
INSERT INTO cliente (id_cliente, rut, nombre, telefono) VALUES
    (1, '11111111-1', 'Camila Rojas',   '912345678'),
    (2, '22222222-2', 'Pedro Soto',     '987654321'),
    (3, '12345678-5', 'Valentina Muñoz', '955512345');

INSERT INTO vehiculo (id_vehiculo, patente, marca, modelo, anio, id_cliente) VALUES
    (1, 'BBCL12', 'Toyota', 'Yaris',  2018, 1),
    (2, 'KLR45',  'Honda',  'CB 190', 2021, 2),
    (3, 'PRTS88', 'Nissan', 'Navara', 2020, 3),
    (4, 'GHJK34', 'Suzuki', 'Swift',  2016, 2);

INSERT INTO auto (id_vehiculo, numero_puertas) VALUES (1, 4), (4, 5);
INSERT INTO moto (id_vehiculo, cilindrada) VALUES (2, 190);
INSERT INTO camioneta (id_vehiculo, capacidad_carga) VALUES (3, 1100);

INSERT INTO orden_trabajo (fecha, descripcion, costo_base, descuento, estado, id_vehiculo) VALUES
    ('2026-12-01', 'Cambio de aceite y filtro', 40000, 0,  'ENTREGADA',  1),
    ('2026-12-10', 'Cambio de pastillas de freno', 60000, 10, 'EN_PROCESO', 3),
    ('2026-12-15', 'Ajuste de cadena', 20000, 0,  'PENDIENTE',  2);
