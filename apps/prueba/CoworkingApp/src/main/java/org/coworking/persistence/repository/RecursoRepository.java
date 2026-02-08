package org.coworking.persistence.repository;

import org.coworking.persistence.entity.RecursoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RecursoRepository extends JpaRepository<RecursoEntity, Long> {

    @Query("SELECT r FROM RecursoEntity r WHERE r.tipo = :tipo")
    List<RecursoEntity> findByTipo(@Param("tipo") String tipo);

    @Query("SELECT r FROM RecursoEntity r WHERE r.estado = :estado")
    List<RecursoEntity> findByEstado(@Param("estado") String estado);

    @Query("SELECT r FROM RecursoEntity r WHERE r.capacidad >= :capacidadMinima")
    List<RecursoEntity> findByCapacidadMinima(@Param("capacidadMinima") Integer capacidadMinima);

    @Query("SELECT r FROM RecursoEntity r WHERE r.precioPorHora BETWEEN :precioMin AND :precioMax")
    List<RecursoEntity> findByPrecioPorHoraBetween(@Param("precioMin") BigDecimal precioMin, @Param("precioMax") BigDecimal precioMax);

    @Query("SELECT r FROM RecursoEntity r WHERE r.nombre LIKE %:nombre%")
    List<RecursoEntity> findByNombreContaining(@Param("nombre") String nombre);

    @Query("SELECT r FROM RecursoEntity r WHERE r.estado = 'DISPONIBLE' AND r.capacidad >= :capacidadRequerida")
    List<RecursoEntity> findRecursosDisponibles(@Param("capacidadRequerida") Integer capacidadRequerida);

    @Query("SELECT COUNT(r) FROM RecursoEntity r WHERE r.estado = 'DISPONIBLE'")
    long countRecursosDisponibles();

    @Query("SELECT r FROM RecursoEntity r ORDER BY r.precioPorHora ASC")
    List<RecursoEntity> findAllOrderByPrecioPorHoraAsc();

    @Query("SELECT r FROM RecursoEntity r ORDER BY r.capacidad DESC")
    List<RecursoEntity> findAllOrderByCapacidadDesc();


    @Query("SELECT r FROM RecursoEntity r WHERE r.estado = 'DISPONIBLE'")
    List<RecursoEntity> findByDisponibleTrue();

    @Query("SELECT r FROM RecursoEntity r WHERE r.capacidad >= :capacidad")
    List<RecursoEntity> findByCapacidadGreaterThanEqual(@Param("capacidad") Integer capacidad);

    @Query("SELECT r FROM RecursoEntity r WHERE r.precioPorHora <= :precioMaximo")
    List<RecursoEntity> findByPrecioPorHoraLessThanEqual(@Param("precioMaximo") BigDecimal precioMaximo);

    @Query("SELECT DISTINCT r FROM RecursoEntity r JOIN ReservaEntity res ON r.id = res.recursoEntity.id WHERE res.estado = 'CONFIRMADA'")
    List<RecursoEntity> findConReservasActivas();

    long countByTipo(String tipo);

    @Query("SELECT r FROM RecursoEntity r LEFT JOIN ReservaEntity res ON r.id = res.recursoEntity.id WHERE res.estado = 'CONFIRMADA' GROUP BY r ORDER BY COUNT(res) DESC")
    List<RecursoEntity> findMasReservados(@Param("limit") int limit);
}
