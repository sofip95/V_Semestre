package org.coworking.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO COMPLETO de reservas - Para LECTURA/RESPUESTAS
 *
 * ¿POR QUÉ ESTE DTO?
 * - Se usa cuando DEVOLVEMOS información completa al cliente
 * - Contiene campos auto-generados (ID, fechas) que el cliente necesita ver
 * - Optimiza la respuesta incluyendo datos relacionados en una sola consulta
 *
 * USO: GET /reservas/{id}, GET /reservas, respuestas de POST/PUT
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Información de la reserva")
public class ReservaDTO {

    @Schema(description = "ID único de la reserva", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "ID del usuario que realiza la reserva", example = "1", required = true)
    private Long usuarioId;

    @Schema(description = "ID del recurso reservado", example = "1", required = true)
    private Long recursoId;

    @Schema(description = "Fecha y hora de inicio de la reserva", example = "2025-01-15T09:00:00", required = true)
    private LocalDateTime fechaInicio;

    @Schema(description = "Fecha y hora de fin de la reserva", example = "2025-01-15T17:00:00", required = true)
    private LocalDateTime fechaFin;


    @Schema(description = "Estado de la reserva", example = "CONFIRMADA", required = true, allowableValues = {"PENDIENTE", "ACTIVA", "CANCELADA", "COMPLETADA"})
    private String estado;

    @Schema(description = "Notas adicionales de la reserva", example = "Reserva para reunión de equipo")
    private String notas;

    @Schema(description = "Fecha y hora de creación del registro", example = "2025-01-15T10:30:00", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;

    @Schema(description = "Fecha y hora de última actualización", example = "2025-01-15T15:45:00", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updatedAt;

}
