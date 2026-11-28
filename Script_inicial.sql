-- Script de inicializacion para MySQL (opcional, la aplicacion tambien crea la tabla automaticamente)
CREATE DATABASE IF NOT EXISTS cafeteria_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE cafeteria_db;

CREATE TABLE IF NOT EXISTS historial_descuentos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    monto_original DECIMAL(10,2) NOT NULL,
    descuento DECIMAL(10,2) NOT NULL,
    monto_final DECIMAL(10,2) NOT NULL,
    regla VARCHAR(120) NOT NULL,
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
