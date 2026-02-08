CREATE TABLE NOTIFICACION (
    id_notificacion UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    mensaje TEXT NOT NULL,
    tipo VARCHAR(50) NOT NULL,
    fecha_creacion DATE NOT NULL,
    estado VARCHAR(50) NOT NULL,
    usuario_id UUID NOT NULL
);