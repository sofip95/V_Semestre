package org.coworking.persistence.repository;

import org.coworking.persistence.entity.ReporteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositorio para operaciones de base de datos de reportes
 */
@Repository
public interface ReporteRepository extends JpaRepository<ReporteEntity, Long> {

    /**
     * Buscar reportes por tipo
     */
    List<ReporteEntity> findByTipo(String tipo);

    /**
     * Buscar reportes por usuario que los generó
     */
    List<ReporteEntity> findByGeneradoPor(Long generadoPor);

    /**
     * Buscar reportes en un rango de fechas de generación
     */
    List<ReporteEntity> findByFechaGeneracionBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);

    /**
     * Buscar reportes por tipo y usuario
     */
    List<ReporteEntity> findByTipoAndGeneradoPor(String tipo, Long generadoPor);

    /**
     * Buscar reportes con fecha de fin del período antes de una fecha
     */
    List<ReporteEntity> findByFechaFinBefore(LocalDateTime fecha);

    /**
     * Contar reportes por tipo
     */
    long countByTipo(String tipo);

    /**
     * Buscar reportes por título (contiene)
     */
    List<ReporteEntity> findByTituloContainingIgnoreCase(String titulo);

    /**
     * Obtener reportes generados en los últimos N días
     */
    @Query("SELECT r FROM ReporteEntity r WHERE r.fechaGeneracion >= :fechaDesde ORDER BY r.fechaGeneracion DESC")
    List<ReporteEntity> findReportesRecientes(@Param("fechaDesde") LocalDateTime fechaDesde);

    /**
     * Obtener estadísticas de reportes por tipo
     */
    @Query("SELECT r.tipo, COUNT(r) FROM ReporteEntity r GROUP BY r.tipo")
    List<Object[]> getEstadisticasPorTipo();
}
