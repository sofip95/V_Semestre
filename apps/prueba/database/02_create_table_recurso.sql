CREATE TABLE RECURSO (
    id_recurso UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nombre VARCHAR(100) NOT NULL,
    tipo VARCHAR(50) NOT NULL,
    descripcion TEXT,
    capacidad INTEGER NOT NULL,
    estado VARCHAR(50) NOT NULL
);