-- Usuario administrador por defecto
INSERT INTO USUARIO (correo, nombre, contraseña, rol, estado) 
VALUES ('admin@reservas.com', 'Administrador del Sistema', '$2b$10$TuHashSeguroAquí', 'admin', 'activo')
ON CONFLICT (correo) DO NOTHING;