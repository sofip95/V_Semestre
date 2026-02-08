-- Datos iniciales para roles (opcional, ya que el campo tiene valor por defecto)
INSERT INTO USUARIO (correo, nombre, contraseña, rol) 
VALUES 
('admin@system.com', 'Administrador', '$2b$10$examplehash', 'admin'),
('moderator@system.com', 'Moderador', '$2b$10$examplehash', 'moderator')
ON CONFLICT (correo) DO NOTHING;