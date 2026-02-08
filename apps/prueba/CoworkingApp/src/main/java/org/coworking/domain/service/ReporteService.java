package org.coworking.domain.service;

import org.coworking.domain.dto.ReporteDTO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio para operaciones de reportes
 */
public interface ReporteService {

    /**
     * Crear un nuevo reporte
     */
    ReporteDTO createReporte(ReporteDTO reporteDTO);

    /**
     * Obtener reporte por ID
     */
    ReporteDTO getReporteById(Long id);

    /**
     * Obtener todos los reportes
     */
    List<ReporteDTO> getAllReportes();

    /**
     * Actualizar reporte existente
     */
    ReporteDTO updateReporte(Long id, ReporteDTO reporteDTO);

    /**
     * Eliminar reporte
     */
    void deleteReporte(Long id);

    /**
     * Obtener reportes por tipo
     */
    List<ReporteDTO> getReportesByTipo(String tipo);

    /**
     * Obtener reportes por usuario que los generó
     */
    List<ReporteDTO> getReportesByGeneradoPor(Long generadoPor);

    /**
     * Obtener reportes en un rango de fechas de generación
     */
    List<ReporteDTO> getReportesByFechaGeneracionBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);

    /**
     * Obtener reportes por tipo y usuario
     */
    List<ReporteDTO> getReportesByTipoAndGeneradoPor(String tipo, Long generadoPor);

    /**
     * Generar reporte de uso de recursos
     */
    ReporteDTO generarReporteUsoRecursos(LocalDateTime fechaInicio, LocalDateTime fechaFin, Long generadoPor);

    /**
     * Generar reporte de ingresos
     */
    ReporteDTO generarReporteIngresos(LocalDateTime fechaInicio, LocalDateTime fechaFin, Long generadoPor);

    /**
     * Generar reporte de ocupación
     */
    ReporteDTO generarReporteOcupacion(LocalDateTime fechaInicio, LocalDateTime fechaFin, Long generadoPor);

    /**
     * Generar reporte de usuarios
     */
    ReporteDTO generarReporteUsuarios(LocalDateTime fechaInicio, LocalDateTime fechaFin, Long generadoPor);

    /**
     * Obtener reportes recientes (últimos 30 días)
     */
    List<ReporteDTO> getReportesRecientes();

    /**
     * Buscar reportes por título
     */
    List<ReporteDTO> buscarReportesPorTitulo(String titulo);

    /**
     * Obtener estadísticas de reportes por tipo
     */
    List<Object[]> getEstadisticasPorTipo();

    /**
     * Contar total de reportes
     */
    long getTotalReportes();

    /**
     * Contar reportes por tipo
     */
    long getTotalReportesPorTipo(String tipo);
}
