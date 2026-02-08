package org.coworking.domain.service;

import org.coworking.domain.dto.RecursoDTO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio para operaciones de negocio con recursos
 */
public interface RecursoService {

    /**
     * Crear un nuevo recurso
     */
    RecursoDTO createRecurso(RecursoDTO recursoDTO);

    /**
     * Buscar recurso por ID
     */
    RecursoDTO getRecursoById(Long id);

    /**
     * Obtener todos los recursos
     */
    List<RecursoDTO> getAllRecursos();

    /**
     * Actualizar recurso existente
     */
    RecursoDTO updateRecurso(Long id, RecursoDTO recursoDTO);

    /**
     * Eliminar recurso
     */
    void deleteRecurso(Long id);

    /**
     * Buscar recursos por tipo
     */
    List<RecursoDTO> getRecursosByTipo(String tipo);

    /**
     * Buscar recursos disponibles
     */
    List<RecursoDTO> getRecursosDisponibles();

    /**
     * Buscar recursos por capacidad mínima
     */
    List<RecursoDTO> getRecursosByCapacidadMinima(Integer capacidad);

    /**
     * Buscar recursos por precio por hora menor o igual
     */
    List<RecursoDTO> getRecursosByPrecioHoraMaximo(java.math.BigDecimal precioMaximo);


    /**
     * Verificar disponibilidad de recurso en fechas específicas
     */
    boolean isRecursoDisponible(Long recursoId, LocalDateTime inicio, LocalDateTime fin);

    /**
     * Obtener recursos con reservas activas
     */
    List<RecursoDTO> getRecursosConReservasActivas();

    /**
     * Obtener conteo total de recursos
     */
    long getTotalRecursosCount();

    /**
     * Obtener conteo de recursos por tipo
     */
    long getRecursosCountByTipo(String tipo);

    /**
     * Obtener recursos más reservados
     */
    List<RecursoDTO> getRecursosMasReservados(int limit);
}
