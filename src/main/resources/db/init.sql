-- Script de inicialización de la base de datos en MySQL

-- Crear la base de datos
CREATE DATABASE IF NOT EXISTS minitpv_db;

-- Usar la base de datos
USE minitpv_db;

-- Ejecutar el schema
SOURCE schema.sql;

-- Ejecutar los datos iniciales
SOURCE data.sql;

-- Verificación
SELECT 'Base de datos creada correctamente' AS status;
SELECT COUNT(*) as total_productos FROM products;
