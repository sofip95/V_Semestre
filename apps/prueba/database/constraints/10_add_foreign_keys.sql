-- Llaves foráneas para SUSCRIPCION
ALTER TABLE SUSCRIPCION
ADD CONSTRAINT fk_suscripcion_usuario
FOREIGN KEY (usuario_id) REFERENCES USUARIO(id_usuario);

-- Llaves foráneas para RESERVA
ALTER TABLE RESERVA
ADD CONSTRAINT fk_reserva_usuario
FOREIGN KEY (usuario_id) REFERENCES USUARIO(id_usuario),
ADD CONSTRAINT fk_reserva_recurso
FOREIGN KEY (recurso_id) REFERENCES RECURSO(id_recurso);

-- Llaves foráneas para PAGO
ALTER TABLE PAGO
ADD CONSTRAINT fk_pago_usuario
FOREIGN KEY (usuario_id) REFERENCES USUARIO(id_usuario),
ADD CONSTRAINT fk_pago_reserva
FOREIGN KEY (reserva_id) REFERENCES RESERVA(id_reserva);

-- Llaves foráneas para NOTIFICACION
ALTER TABLE NOTIFICACION
ADD CONSTRAINT fk_notificacion_usuario
FOREIGN KEY (usuario_id) REFERENCES USUARIO(id_usuario);

-- Llaves foráneas para REPORTE
ALTER TABLE REPORTE
ADD CONSTRAINT fk_reporte_usuario
FOREIGN KEY (usuario_id) REFERENCES USUARIO(id_usuario);