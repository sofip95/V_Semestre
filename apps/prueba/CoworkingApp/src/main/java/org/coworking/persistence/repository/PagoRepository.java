package org.coworking.persistence.repository;

import org.coworking.persistence.entity.PagoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositorio para operaciones de base de datos con pagos
 */
@Repository
public interface PagoRepository extends JpaRepository<PagoEntity, Long> {

    /**
     * Buscar pagos por usuario
     */
    List<PagoEntity> findByUsuarioId_Id(Long usuarioId);

    /**
     * Buscar pagos por reserva
     */
    List<PagoEntity> findByReservaEntity_Id(Long reservaId);

    /**
     * Buscar pagos por estado
     */
    List<PagoEntity> findByEstado(PagoEntity.EstadoPago estado);

    /**
     * Buscar pagos por método de pago
     */
    List<PagoEntity> findByMetodoPago(PagoEntity.MetodoPago metodoPago);

    /**
     * Buscar pagos en un rango de fechas
     */
    List<PagoEntity> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    /**
     * Buscar pagos por monto mayor a
     */
    List<PagoEntity> findByMontoGreaterThan(BigDecimal monto);

    /**
     * Buscar pagos por referencia externa
     */
    List<PagoEntity> findByReferenciaExterna(String referenciaExterna);

    /**
     * Buscar pagos pendientes
     */
    @Query("SELECT p FROM PagoEntity p WHERE p.estado = 'PENDIENTE'")
    List<PagoEntity> findPagosPendientes();

    /**
     * Buscar pagos por usuario y estado
     */
    List<PagoEntity> findByUsuarioId_IdAndEstado(Long usuarioId, PagoEntity.EstadoPago estado);

    /**
     * Buscar pagos por reserva y estado
     */
    List<PagoEntity> findByReservaEntity_IdAndEstado(Long reservaId, PagoEntity.EstadoPago estado);

    /**
     * Calcular suma total de pagos por usuario
     */
    @Query("SELECT COALESCE(SUM(p.monto), 0) FROM PagoEntity p WHERE p.usuarioId.id = :usuarioId AND p.estado = 'COMPLETADO'")
    BigDecimal sumMontoByUsuarioIdAndEstadoCompletado(@Param("usuarioId") Long usuarioId);

    /**
     * Calcular suma total de pagos en un rango de fechas
     */
    @Query("SELECT COALESCE(SUM(p.monto), 0) FROM PagoEntity p WHERE p.createdAt BETWEEN :start AND :end AND p.estado = 'COMPLETADO'")
    BigDecimal sumMontoByCreatedAtBetweenAndEstadoCompletado(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    /**
     * Contar pagos por usuario
     */
    long countByUsuarioId_Id(Long usuarioId);

    /**
     * Contar pagos por estado
     */
    long countByEstado(PagoEntity.EstadoPago estado);

    /**
     * Contar pagos por método de pago
     */
    long countByMetodoPago(PagoEntity.MetodoPago metodoPago);

    // Métodos adicionales requeridos por el DAO
    List<PagoEntity> findByEstado(String estado);

    List<PagoEntity> findByMetodoPago(String metodoPago);

    List<PagoEntity> findByFechaPagoBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT COALESCE(SUM(p.monto), 0) FROM PagoEntity p WHERE p.usuarioId.id = :usuarioId")
    BigDecimal sumMontoByUsuarioId(@Param("usuarioId") Long usuarioId);

    @Query("SELECT COALESCE(SUM(p.monto), 0) FROM PagoEntity p WHERE p.fechaPago BETWEEN :start AND :end")
    BigDecimal sumMontoByFechaPagoBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    long countByEstado(String estado);

    long countByMetodoPago(String metodoPago);
}
