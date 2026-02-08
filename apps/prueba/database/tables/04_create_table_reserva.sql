CREATE TABLE RESERVA (
    id_reserva UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    fecha_inicio TIMESTAMP NOT NULL,
    fecha_fin TIMESTAMP NOT NULL,
    estado VARCHAR(50) NOT NULL,
    usuario_id UUID NOT NULL,
    recurso_id UUID NOT NULL
);