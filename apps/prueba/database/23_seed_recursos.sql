-- Recursos iniciales de ejemplo
INSERT INTO RECURSO (nombre, tipo, descripcion, capacidad) 
VALUES 
('Sala de Conferencias A', 'sala', 'Sala equipada con proyector y aire acondicionado', 20),
('Cancha de Fútbol 7', 'deporte', 'Cancha de fútbol 7 con césped artificial', 14),
('Laboratorio de Computación 1', 'aula', 'Laboratorio con 25 computadoras', 25)
ON CONFLICT DO NOTHING;