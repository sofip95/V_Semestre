package org.coworking.domain.service;

import org.coworking.domain.dto.ReservaDTO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio para operaciones de negocio con reservas
 */
public interface ReservaService {

    /**
     * Crear una nueva reserva
     */
    ReservaDTO createReserva(ReservaDTO reservaDTO);

    /**
     * Buscar reserva por ID
     */
    ReservaDTO getReservaById(Long id);

    /**
     * Obtener todas las reservas
     */
    List<ReservaDTO> getAllReservas();

    /**
     * Actualizar reserva existente
     */
    ReservaDTO updateReserva(Long id, ReservaDTO reservaDTO);

    /**
     * Eliminar reserva
     */
    void deleteReserva(Long id);

    /**
     * Buscar reservas por usuario
     */
    List<ReservaDTO> getReservasByUsuario(Long usuarioId);

    /**
     * Buscar reservas por recurso
     */
    List<ReservaDTO> getReservasByRecurso(Long recursoId);

    /**
     * Buscar reservas por estado
     */
    List<ReservaDTO> getReservasByEstado(String estado);

    /**
     * Buscar reservas activas
     */
    List<ReservaDTO> getReservasActivas();

    /**
     * Buscar reservas en rango de fechas
     */
    List<ReservaDTO> getReservasByFechaRange(LocalDateTime start, LocalDateTime end);

    /**
     * Buscar reservas futuras
     */
    List<ReservaDTO> getReservasFuturas();

    /**
     * Verificar disponibilidad de recurso en horario específico
     */
    boolean isRecursoDisponible(Long recursoId, LocalDateTime fechaInicio, LocalDateTime fechaFin);

    /**
     * Cancelar reserva
     */
    ReservaDTO cancelarReserva(Long id);

    /**
     * Confirmar reserva
     */
    ReservaDTO confirmarReserva(Long id);

    /**
     * Completar reserva
     */
    ReservaDTO completarReserva(Long id);

    /**
     * Obtener total de reservas
     */
    long getTotalReservasCount();

    /**
     * Obtener conteo de reservas por usuario
     */
    long getReservasCountByUsuario(Long usuarioId);

    /**
     * Obtener conteo de reservas por recurso
     */
    long getReservasCountByRecurso(Long recursoId);
}
