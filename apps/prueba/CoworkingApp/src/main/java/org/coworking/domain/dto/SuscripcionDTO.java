package org.coworking.domain.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO COMPLETO de suscripciones - Para LECTURA/RESPUESTAS
 *
 * ¿POR QUÉ ESTE DTO?
 * - Se usa cuando DEVOLVEMOS información completa al cliente
 * - Contiene campos auto-generados (ID, fechas) que el cliente necesita ver
 * - Optimiza la respuesta incluyendo datos relacionados en una sola consulta
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Información de la suscripción")
public class SuscripcionDTO {

    @Schema(description = "ID único de la suscripción", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Tipo de suscripción", example = "BASICO", required = true, allowableValues = {"MENSUAL", "SEMESTRAL", "ANUAL"})
    private String tipo;

    @Schema(description = "Estado de la suscripción", example = "ACTIVA", required = true, allowableValues = {"ACTIVA", "VENCIDA", "CANCELADA"})
    private String estado;

    @Schema(description = "Precio mensual de la suscripción", example = "100000.00", required = true, minimum = "0.00")
    private BigDecimal precioMensual;

    @Schema(description = "Fecha de inicio de la suscripción", example = "2025-01-01T00:00:00")
    private LocalDateTime fechaInicio;

    @Schema(description = "Fecha de fin de la suscripción", example = "2025-12-31T23:59:59")
    private LocalDateTime fechaFin;

    @Schema(description = "Fecha y hora de creación del registro", example = "2025-01-01T10:30:00", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;

    @Schema(description = "Fecha y hora de última actualización", example = "2025-01-15T15:45:00", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updatedAt;

}
