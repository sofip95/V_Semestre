-- Script para crear la base de datos
DROP DATABASE IF EXISTS gestion_reservas;
CREATE DATABASE gestion_reservas
    WITH 
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'es_ES.UTF-8'
    LC_CTYPE = 'es_ES.UTF-8'
    CONNECTION LIMIT = -1;

\c gestion_reservas;