package org.coworking.persistence.repository;

import org.coworking.persistence.entity.NotificacionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificacionRepository extends JpaRepository<NotificacionEntity, Long> {

    @Query("SELECT n FROM NotificacionEntity n WHERE n.usuario.id = :usuarioId ORDER BY n.fechaCreacion DESC")
    List<NotificacionEntity> findByUsuarioIdOrderByFechaCreacionDesc(@Param("usuarioId") Long usuarioId);

    @Query("SELECT n FROM NotificacionEntity n WHERE n.estado = :estado")
    List<NotificacionEntity> findByEstado(@Param("estado") String estado);

    @Query("SELECT n FROM NotificacionEntity n WHERE n.tipo = :tipo")
    List<NotificacionEntity> findByTipo(@Param("tipo") String tipo);

    @Query("SELECT n FROM NotificacionEntity n WHERE n.fechaCreacion BETWEEN :fechaInicio AND :fechaFin")
    List<NotificacionEntity> findByFechaCreacionBetween(@Param("fechaInicio") LocalDateTime fechaInicio, @Param("fechaFin") LocalDateTime fechaFin);

    @Query("SELECT n FROM NotificacionEntity n WHERE n.usuario.id = :usuarioId AND n.estado = :estado")
    List<NotificacionEntity> findByUsuarioIdAndEstado(@Param("usuarioId") Long usuarioId, @Param("estado") String estado);

    @Query("SELECT COUNT(n) FROM NotificacionEntity n WHERE n.usuario.id = :usuarioId AND n.estado = 'NO_LEIDA'")
    long countByUsuarioIdAndEstadoNoLeida(@Param("usuarioId") Long usuarioId);

    @Query("SELECT n FROM NotificacionEntity n WHERE n.usuario.id = :usuarioId AND n.estado = 'NO_LEIDA'")
    List<NotificacionEntity> findByUsuarioIdAndNoLeida(@Param("usuarioId") Long usuarioId);

    // Métodos adicionales requeridos por el DAO
    List<NotificacionEntity> findByUsuarioId(Long usuarioId);

    List<NotificacionEntity> findByUsuarioIdOrderByFechaEnvioDesc(Long usuarioId);

    int deleteByFechaEnvioBefore(LocalDateTime fecha);
}
