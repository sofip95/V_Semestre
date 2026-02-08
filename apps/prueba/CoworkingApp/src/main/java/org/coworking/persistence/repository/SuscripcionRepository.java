package org.coworking.persistence.repository;

import org.coworking.persistence.entity.SuscripcionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SuscripcionRepository extends JpaRepository<SuscripcionEntity, Long> {

    @Query("SELECT s FROM SuscripcionEntity s WHERE s.usuario.id = :usuarioId ORDER BY s.fechaCreacion DESC")
    List<SuscripcionEntity> findByUsuarioIdOrderByFechaCreacionDesc(@Param("usuarioId") Long usuarioId);

    @Query("SELECT s FROM SuscripcionEntity s WHERE s.estado = :estado")
    List<SuscripcionEntity> findByEstado(@Param("estado") String estado);

    @Query("SELECT s FROM SuscripcionEntity s WHERE s.fechaFin < :fechaActual AND s.estado = 'ACTIVA'")
    List<SuscripcionEntity> findSuscripcionesExpiradas(@Param("fechaActual") LocalDateTime fechaActual);

    @Query("SELECT s FROM SuscripcionEntity s WHERE s.fechaInicio BETWEEN :fechaInicio AND :fechaFin")
    List<SuscripcionEntity> findByFechaInicioBetween(@Param("fechaInicio") LocalDateTime fechaInicio, @Param("fechaFin") LocalDateTime fechaFin);

    @Query("SELECT s FROM SuscripcionEntity s WHERE s.usuario.id = :usuarioId AND s.estado = :estado")
    List<SuscripcionEntity> findByUsuarioIdAndEstado(@Param("usuarioId") Long usuarioId, @Param("estado") String estado);

    @Query("SELECT COUNT(s) FROM SuscripcionEntity s WHERE s.estado = 'ACTIVA'")
    long countSuscripcionesActivas();

    // Métodos adicionales requeridos por el DAO
    List<SuscripcionEntity> findByUsuarioId(Long usuarioId);

    @Query("SELECT s FROM SuscripcionEntity s WHERE s.nombrePlan = :tipo")
    List<SuscripcionEntity> findByTipo(@Param("tipo") String tipo);

    List<SuscripcionEntity> findByFechaFinBefore(LocalDateTime fecha);

    long countByEstado(String estado);

    @Query("SELECT SUM(s.precioMensual) FROM SuscripcionEntity s WHERE s.estado = :estado")
    Double sumPrecioMensualByEstado(@Param("estado") String estado);
}
