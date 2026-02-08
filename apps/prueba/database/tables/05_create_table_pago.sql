CREATE TABLE PAGO (
    id_pago UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    monto DECIMAL(10, 2) NOT NULL,
    estado VARCHAR(50) NOT NULL,
    referencia VARCHAR(100) NOT NULL,
    usuario_id UUID NOT NULL,
    reserva_id UUID NOT NULL
);