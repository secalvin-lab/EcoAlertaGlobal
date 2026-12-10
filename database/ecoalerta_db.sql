CREATE DATABASE IF NOT EXISTS ecoalerta_db;
USE ecoalerta_db;

CREATE TABLE inspector_ambiental (
                                     rut VARCHAR(12) PRIMARY KEY,
                                     nombre_completo VARCHAR(100) NOT NULL,
                                     telefono CHAR(9) NOT NULL
);

CREATE TABLE registro_impacto (
                                  codigo_bitacora VARCHAR(10) PRIMARY KEY,
                                  tipo_caso ENUM('TRAFICO', 'DEFORESTACION', 'PATRULLA') NOT NULL,
                                  codigo_ecorregion VARCHAR(20) NOT NULL,
                                  especie_ecosistema VARCHAR(100) NOT NULL,
                                  anio_deteccion INT NOT NULL,
                                  distancia_km DECIMAL(8,2) NOT NULL,
                                  estado ENUM('DENUNCIADO', 'EN_INSPECCION', 'EN_CONTENCION', 'FINALIZADO') NOT NULL DEFAULT 'DENUNCIADO',
                                  rut_inspector VARCHAR(12) NOT NULL,
                                  biomasa_kg DECIMAL(8,2) NULL,
                                  categoria_amenaza VARCHAR(20) NULL,
                                  superficie_ha DECIMAL(8,2) NULL,
                                  tipo_actividad VARCHAR(20) NULL,
                                  capacidad_carga_kg DECIMAL(8,2) NULL,
                                  cantidad_agentes INT NULL,
                                  costo_estimado DECIMAL(10,2) NOT NULL,
                                  CONSTRAINT fk_registro_inspector FOREIGN KEY (rut_inspector)
                                      REFERENCES inspector_ambiental(rut)
                                      ON UPDATE CASCADE ON DELETE RESTRICT
);

INSERT INTO inspector_ambiental (rut, nombre_completo, telefono)
VALUES ('12345678-9', 'Camila Rojas', '987654321');