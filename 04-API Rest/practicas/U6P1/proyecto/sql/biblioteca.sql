-- Ejecutar solo en una instalación de prácticas, tras comprobar el nombre.
CREATE DATABASE IF NOT EXISTS u6p1_biblioteca CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE u6p1_biblioteca;

CREATE TABLE IF NOT EXISTS libro (
    id BIGINT NOT NULL AUTO_INCREMENT,
    titulo VARCHAR(100) NOT NULL,
    autor VARCHAR(100) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

-- Repetir el script no modifica registros existentes. Repone los identificadores
-- de ejemplo que falten, pero no restaura el estado inicial de la tabla.
INSERT INTO libro (id, titulo, autor)
SELECT 1, 'El camino', 'Miguel Delibes'
WHERE NOT EXISTS (SELECT 1 FROM libro WHERE id = 1);
INSERT INTO libro (id, titulo, autor)
SELECT 2, 'Nada', 'Carmen Laforet'
WHERE NOT EXISTS (SELECT 1 FROM libro WHERE id = 2);
