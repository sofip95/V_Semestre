CREATE TABLE REPORTE (
    id_reporte UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tipo VARCHAR(50) NOT NULL,
    descripcion TEXT,
    fecha_generacion TIMESTAMP NOT NULL,
    contenido TEXT NOT NULL,
    usuario_id UUID NOT NULL
);