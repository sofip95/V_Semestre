package org.coworking.persistence.dao;

import org.coworking.domain.dto.ReporteDTO;
import org.coworking.persistence.entity.ReporteEntity;
import org.coworking.persistence.mapper.ReporteMapper;
import org.coworking.persistence.repository.ReporteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * DAO para operaciones de persistencia de reportes
 */
@Repository
@RequiredArgsConstructor
public class ReporteDAO {

    private final ReporteRepository reporteRepository;
    private final ReporteMapper reporteMapper;

    /**
     * Crear un nuevo reporte
     */
    public ReporteDTO save(ReporteDTO reporteDTO) {
        ReporteEntity entity = reporteMapper.toEntity(reporteDTO);
        ReporteEntity savedEntity = reporteRepository.save(entity);
        return reporteMapper.toDTO(savedEntity);
    }

    /**
     * Buscar reporte por ID
     */
    public Optional<ReporteDTO> findById(Long id) {
        return reporteRepository.findById(id)
                .map(reporteMapper::toDTO);
    }

    /**
     * Buscar todos los reportes
     */
    public List<ReporteDTO> findAll() {
        List<ReporteEntity> entities = reporteRepository.findAll();
        return reporteMapper.toDTOList(entities);
    }

    /**
     * Actualizar reporte existente
     */
    public Optional<ReporteDTO> update(Long id, ReporteDTO reporteDTO) {
        return reporteRepository.findById(id)
                .map(existingEntity -> {
                    reporteMapper.updateEntityFromDTO(reporteDTO, existingEntity);
                    ReporteEntity updatedEntity = reporteRepository.save(existingEntity);
                    return reporteMapper.toDTO(updatedEntity);
                });
    }

    /**
     * Eliminar reporte por ID
     */
    public boolean deleteById(Long id) {
        if (reporteRepository.existsById(id)) {
            reporteRepository.deleteById(id);
            return true;
        }
        return false;
    }

    /**
     * Buscar reportes por tipo
     */
    public List<ReporteDTO> findByTipo(String tipo) {
        List<ReporteEntity> entities = reporteRepository.findByTipo(tipo);
        return reporteMapper.toDTOList(entities);
    }

    /**
     * Buscar reportes por usuario que los generó
     */
    public List<ReporteDTO> findByGeneradoPor(Long generadoPor) {
        List<ReporteEntity> entities = reporteRepository.findByGeneradoPor(generadoPor);
        return reporteMapper.toDTOList(entities);
    }

    /**
     * Buscar reportes en un rango de fechas de generación
     */
    public List<ReporteDTO> findByFechaGeneracionBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        List<ReporteEntity> entities = reporteRepository.findByFechaGeneracionBetween(fechaInicio, fechaFin);
        return reporteMapper.toDTOList(entities);
    }

    /**
     * Buscar reportes por tipo y usuario
     */
    public List<ReporteDTO> findByTipoAndGeneradoPor(String tipo, Long generadoPor) {
        List<ReporteEntity> entities = reporteRepository.findByTipoAndGeneradoPor(tipo, generadoPor);
        return reporteMapper.toDTOList(entities);
    }

    /**
     * Buscar reportes con fecha de fin del período antes de una fecha
     */
    public List<ReporteDTO> findByFechaFinBefore(LocalDateTime fecha) {
        List<ReporteEntity> entities = reporteRepository.findByFechaFinBefore(fecha);
        return reporteMapper.toDTOList(entities);
    }

    /**
     * Contar total de reportes
     */
    public long count() {
        return reporteRepository.count();
    }

    /**
     * Contar reportes por tipo
     */
    public long countByTipo(String tipo) {
        return reporteRepository.countByTipo(tipo);
    }

    /**
     * Buscar reportes por título (contiene)
     */
    public List<ReporteDTO> findByTituloContainingIgnoreCase(String titulo) {
        List<ReporteEntity> entities = reporteRepository.findByTituloContainingIgnoreCase(titulo);
        return reporteMapper.toDTOList(entities);
    }

    /**
     * Obtener reportes generados en los últimos N días
     */
    public List<ReporteDTO> findReportesRecientes(LocalDateTime fechaDesde) {
        List<ReporteEntity> entities = reporteRepository.findReportesRecientes(fechaDesde);
        return reporteMapper.toDTOList(entities);
    }

    /**
     * Obtener estadísticas de reportes por tipo
     */
    public List<Object[]> getEstadisticasPorTipo() {
        return reporteRepository.getEstadisticasPorTipo();
    }
}
