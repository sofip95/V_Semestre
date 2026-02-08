package org.coworking.domain.dto;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO COMPLETO de reportes - Para LECTURA/RESPUESTAS
 *
 * ¿POR QUÉ ESTE DTO?
 * - Se usa cuando DEVOLVEMOS información completa al cliente
 * - Contiene campos auto-generados (ID, fechas) que el cliente necesita ver
 * - Optimiza la respuesta incluyendo datos relacionados en una sola consulta
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Información del reporte")
public class ReporteDTO {

    @Schema(description = "ID único del reporte", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "ID del usuario que generó el reporte", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private UsuarioDTO usuarioId;

    @Schema(description = "Título del reporte", example = "Reporte de Estadísticas de Ocupación Mensual - Enero 2025", required = true)
    private String titulo;

    @Schema(description = "Descripción del reporte", example = "Este reporte muestra las estadísticas de ocupación de los recursos durante el mes de enero de 2025.")
    private String descripcion;

    @Schema(description = "Tipo de reporte", example = "OCUPACION", required = true, allowableValues = {"USO_RECURSOS", "INGRESOS", "OCUPACION", "USUARIOS"})
    private String tipo;

    @Schema(description = "Cantidad de registros incluidos en el reporte", example = "100", required = true, minimum = "0")
    private Integer cantidadRegistros;

    @Schema(description = "Contenido del reporte", example = "{\"recursoId\":1,\"ocupacion\":75}", required = true)
    private String contenido;

    @Schema(description = "Fecha y hora de creación del registro", example = "2025-01-31T23:59:59", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;

    @Schema(description = "Fecha y hora de última actualización", example = "2025-01-31T23:59:59", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updatedAt;

}
