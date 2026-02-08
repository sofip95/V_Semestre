package org.coworking.domain.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO COMPLETO de pagos - Para LECTURA/RESPUESTAS
 *
 * ¿POR QUÉ ESTE DTO?
 * - Se usa cuando DEVOLVEMOS información completa al cliente
 * - Contiene campos auto-generados (ID, fechas) que el cliente necesita ver
 * - Optimiza la respuesta incluyendo datos relacionados en una sola consulta
 *
 * USO: GET /pagos/{id}, GET /pagos, respuestas de POST/PUT
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Información de pago")
public class PagoDTO {

    @Schema(description = "ID único del pago", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "ID de la reserva asociada al pago", example = "1", required = true)
    private Long reservaId;

    @Schema(description = "ID del usuario asociado al pago", example = "1", required = true)
    private Long usuarioId;

    @Schema(description = "Descripción del pago", example = "Pago por reserva de sala de reuniones")
    private String descripcion;

    @Schema(description = "Monto del pago", example = "50000.00", required = true)
    private BigDecimal monto;

    @Schema(description = "Método de pago utilizado", example = "TARJETA_CREDITO", required = true, allowableValues = {"EFECTIVO", "TARJETA_CREDITO", "TARJETA_DEBITO", "TRANSFERENCIA", "PAYPAL"})
    private String metodoPago;

    @Schema(description = "Estado del pago", example = "COMPLETADO", required = true, allowableValues = {"PENDIENTE", "COMPLETADO", "FALLIDO", "REEMBOLSADO"})
    private String estado;

    @Schema(description = "Fecha y hora de creación del registro", example = "2025-01-15T10:30:00", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;

    @Schema(description = "Fecha y hora de última actualización", example = "2025-01-15T15:45:00", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updatedAt;
}
