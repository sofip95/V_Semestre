package org.coworking.persistence.repository;

import org.coworking.persistence.entity.ReservaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositorio para operaciones de base de datos con reservas
 */
@Repository
public interface ReservaRepository extends JpaRepository<ReservaEntity, Long> {

    /**
     * Buscar reservas por usuario
     */
    List<ReservaEntity> findByUsuarioEntityId(Long usuarioId);

    /**
     * Buscar reservas por recurso
     */
    List<ReservaEntity> findByRecursoEntityId(Long recursoId);

    /**
     * Buscar reservas por estado
     */
    List<ReservaEntity> findByEstado(ReservaEntity.EstadoReserva estado);

    /**
     * Buscar reservas activas (no canceladas ni completadas)
     */
    @Query("SELECT r FROM ReservaEntity r WHERE r.estado IN ('PENDIENTE', 'CONFIRMADA')")
    List<ReservaEntity> findReservasActivas();

    /**
     * Buscar reservas en un rango de fechas
     */
    List<ReservaEntity> findByFechaInicioBetween(LocalDateTime start, LocalDateTime end);

    /**
     * Buscar reservas que se solapan con un horario específico
     */
    @Query("SELECT r FROM ReservaEntity r WHERE r.recursoEntity.id = :recursoId AND r.estado IN ('PENDIENTE', 'CONFIRMADA') AND ((r.fechaInicio <= :fechaFin AND r.fechaFin >= :fechaInicio))")
    List<ReservaEntity> findReservasSolapadas(@Param("recursoId") Long recursoId, @Param("fechaInicio") LocalDateTime fechaInicio, @Param("fechaFin") LocalDateTime fechaFin);

    /**
     * Buscar reservas futuras
     */
    @Query("SELECT r FROM ReservaEntity r WHERE r.fechaInicio > :now ORDER BY r.fechaInicio ASC")
    List<ReservaEntity> findReservasFuturas(@Param("now") LocalDateTime now);

    /**
     * Buscar reservas por usuario y estado
     */
    List<ReservaEntity> findByUsuarioEntityIdAndEstado(Long usuarioId, ReservaEntity.EstadoReserva estado);

    /**
     * Buscar reservas por recurso y estado
     */
    List<ReservaEntity> findByRecursoEntityIdAndEstado(Long recursoId, ReservaEntity.EstadoReserva estado);

    /**
     * Contar reservas por usuario
     */
    long countByUsuarioEntityId(Long usuarioId);

    /**
     * Contar reservas por recurso
     */
    long countByRecursoEntityId(Long recursoId);

    /**
     * Contar reservas por estado
     */
    long countByEstado(ReservaEntity.EstadoReserva estado);
}
