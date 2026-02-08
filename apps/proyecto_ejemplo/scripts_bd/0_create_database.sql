-- =============================================
-- Script: 0_create_database.sql
-- Descripción: Creación de la base de datos para Tienda Virtual
-- Autor: Sistema
-- Fecha: 2025-09-07
-- =============================================

-- Eliminar la base de datos si existe (para reinstalación limpia)
DROP DATABASE IF EXISTS tienda_online;

-- Crear la base de datos con configuración UTF-8
CREATE DATABASE tienda_online
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci
