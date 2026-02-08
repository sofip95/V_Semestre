package org.coworking.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO COMPLETO de recursos - Para LECTURA/RESPUESTAS
 *
 * ¿POR QUÉ ESTE DTO?
 * - Se usa cuando DEVOLVEMOS información completa al cliente
 * - Contiene campos auto-generados (ID, fechas) que el cliente necesita ver
 * - Optimiza la respuesta incluyendo datos relacionados en una sola consulta
 *
 * USO: GET /recursos/{id}, GET /recursos, respuestas de POST/PUT
 * NOTA: Este DTO incluye campos READ_ONLY que el cliente no puede modificar
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Información del recurso")
public class RecursoDTO {

    @Schema(description = "ID único del recurso", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Nombre del recurso", example = "Sala de Reuniones A", required = true, maxLength = 100)
    private String nombre;

    @Schema(description = "Descripción del recurso", example = "Sala de reuniones equipada con proyector y pizarra")
    private String descripcion;

    @Schema(description = "Tipo de recurso", example = "SALA_REUNION")
    private String tipo;

    @Schema(description = "Ubicación del recurso dentro del coworking", example = "Piso 2, Oficina 203")
    private String ubicacion;

    @Schema(description = "Capacidad máxima del recurso", example = "10", required = true)
    private Integer capacidad;

    @Schema(description = "Precio por hora del recurso", example = "50.00", required = true)
    private BigDecimal precioPorHora;

    @Schema(description = "Estado del recurso", example = "DISPONIBLE", required = true)
    private String estado;

    @Schema(description = "Fecha y hora de creación del registro", example = "2025-01-15T10:30:00", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;

    @Schema(description = "Fecha y hora de última actualización", example = "2025-01-15T15:45:00", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updatedAt;

}
