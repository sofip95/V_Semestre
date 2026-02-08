package org.coworking.domain.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.coworking.domain.dto.ReservaDTO;
import org.coworking.domain.service.ReservaService;
import org.coworking.persistence.dao.ReservaDAO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Implementación del servicio de reservas
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class ReservaServiceImpl implements ReservaService {

    private final ReservaDAO reservaDAO;

    @Override
    public ReservaDTO createReserva(ReservaDTO reservaDTO) {
        log.info("Creando nueva reserva para usuario {} y recurso {}", reservaDTO.getUsuarioId(), reservaDTO.getRecursoId());

        // Validar datos de la reserva
        validateReservaData(reservaDTO);

        // Verificar disponibilidad
        if (!isRecursoDisponible(reservaDTO.getRecursoId(), reservaDTO.getFechaInicio(), reservaDTO.getFechaFin())) {
            throw new IllegalArgumentException("El recurso no está disponible en el horario solicitado");
        }

        // Establecer fechas y estado inicial
        reservaDTO.setEstado("PENDIENTE");
        reservaDTO.setCreatedAt(LocalDateTime.now());
        reservaDTO.setUpdatedAt(LocalDateTime.now());

        // Crear reserva
        ReservaDTO createdReserva = reservaDAO.save(reservaDTO);
        log.info("Reserva creada exitosamente con ID: {}", createdReserva.getId());

        return createdReserva;
    }

    @Override
    @Transactional(readOnly = true)
    public ReservaDTO getReservaById(Long id) {
        log.debug("Buscando reserva por ID: {}", id);

        return reservaDAO.findById(id)
                .orElseThrow(() -> {
                    log.warn("Reserva no encontrada con ID: {}", id);
                    return new RuntimeException("Reserva no encontrada con ID: " + id);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservaDTO> getAllReservas() {
        log.debug("Obteniendo todas las reservas");
        return reservaDAO.findAll();
    }

    @Override
    public ReservaDTO updateReserva(Long id, ReservaDTO reservaDTO) {
        log.info("Actualizando reserva ID: {}", id);

        // Verificar que la reserva existe
        ReservaDTO existingReserva = getReservaById(id);

        // Validar datos de actualización
        validateReservaUpdateData(reservaDTO, existingReserva);

        // Si se cambia el horario, verificar disponibilidad
        if (reservaDTO.getFechaInicio() != null && reservaDTO.getFechaFin() != null) {
            if (!isRecursoDisponibleExcluyendoReserva(reservaDTO.getRecursoId(), reservaDTO.getFechaInicio(), reservaDTO.getFechaFin(), id)) {
                throw new IllegalArgumentException("El recurso no está disponible en el nuevo horario solicitado");
            }
        }

        // Actualizar fecha
        reservaDTO.setUpdatedAt(LocalDateTime.now());

        // Actualizar
        ReservaDTO updatedReserva = reservaDAO.update(id, reservaDTO)
                .orElseThrow(() -> new RuntimeException("Error al actualizar reserva"));

        log.info("Reserva actualizada exitosamente ID: {}", id);
        return updatedReserva;
    }

    @Override
    public void deleteReserva(Long id) {
        log.info("Eliminando reserva ID: {}", id);

        // Verificar que la reserva existe
        getReservaById(id);

        // Eliminar reserva
        boolean deleted = reservaDAO.deleteById(id);
        if (!deleted) {
            throw new RuntimeException("Error al eliminar reserva con ID: " + id);
        }

        log.info("Reserva eliminada exitosamente ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservaDTO> getReservasByUsuario(Long usuarioId) {
        log.debug("Buscando reservas del usuario ID: {}", usuarioId);
        return reservaDAO.findByUsuarioId(usuarioId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservaDTO> getReservasByRecurso(Long recursoId) {
        log.debug("Buscando reservas del recurso ID: {}", recursoId);
        return reservaDAO.findByRecursoId(recursoId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservaDTO> getReservasByEstado(String estado) {
        log.debug("Buscando reservas por estado: {}", estado);
        return reservaDAO.findByEstado(estado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservaDTO> getReservasActivas() {
        log.debug("Obteniendo reservas activas");
        return reservaDAO.findReservasActivas();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservaDTO> getReservasByFechaRange(LocalDateTime start, LocalDateTime end) {
        log.debug("Buscando reservas entre {} y {}", start, end);
        return reservaDAO.findByFechaInicioBetween(start, end);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservaDTO> getReservasFuturas() {
        log.debug("Obteniendo reservas futuras");
        return reservaDAO.findReservasFuturas();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isRecursoDisponible(Long recursoId, LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        List<ReservaDTO> solapadas = reservaDAO.findReservasSolapadas(recursoId, fechaInicio, fechaFin);
        return solapadas.isEmpty();
    }

    @Override
    public ReservaDTO cancelarReserva(Long id) {
        log.info("Cancelando reserva ID: {}", id);

        ReservaDTO reserva = getReservaById(id);
        if (!"PENDIENTE".equals(reserva.getEstado()) && !"CONFIRMADA".equals(reserva.getEstado())) {
            throw new IllegalArgumentException("Solo se pueden cancelar reservas pendientes o confirmadas");
        }

        reserva.setEstado("CANCELADA");
        reserva.setUpdatedAt(LocalDateTime.now());

        return updateReserva(id, reserva);
    }

    @Override
    public ReservaDTO confirmarReserva(Long id) {
        log.info("Confirmando reserva ID: {}", id);

        ReservaDTO reserva = getReservaById(id);
        if (!"PENDIENTE".equals(reserva.getEstado())) {
            throw new IllegalArgumentException("Solo se pueden confirmar reservas pendientes");
        }

        reserva.setEstado("CONFIRMADA");
        reserva.setUpdatedAt(LocalDateTime.now());

        return updateReserva(id, reserva);
    }

    @Override
    public ReservaDTO completarReserva(Long id) {
        log.info("Completando reserva ID: {}", id);

        ReservaDTO reserva = getReservaById(id);
        if (!"CONFIRMADA".equals(reserva.getEstado())) {
            throw new IllegalArgumentException("Solo se pueden completar reservas confirmadas");
        }

        reserva.setEstado("COMPLETADA");
        reserva.setUpdatedAt(LocalDateTime.now());

        return updateReserva(id, reserva);
    }

    @Override
    @Transactional(readOnly = true)
    public long getTotalReservasCount() {
        return reservaDAO.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long getReservasCountByUsuario(Long usuarioId) {
        return reservaDAO.countByUsuarioId(usuarioId);
    }

    @Override
    @Transactional(readOnly = true)
    public long getReservasCountByRecurso(Long recursoId) {
        return reservaDAO.countByRecursoId(recursoId);
    }

    private void validateReservaData(ReservaDTO reservaDTO) {
        if (reservaDTO.getUsuarioId() == null) {
            throw new IllegalArgumentException("El usuario es obligatorio");
        }

        if (reservaDTO.getRecursoId() == null) {
            throw new IllegalArgumentException("El recurso es obligatorio");
        }

        if (reservaDTO.getFechaInicio() == null) {
            throw new IllegalArgumentException("La fecha de inicio es obligatoria");
        }

        if (reservaDTO.getFechaFin() == null) {
            throw new IllegalArgumentException("La fecha de fin es obligatoria");
        }

        if (reservaDTO.getFechaInicio().isAfter(reservaDTO.getFechaFin())) {
            throw new IllegalArgumentException("La fecha de inicio debe ser anterior a la fecha de fin");
        }

        if (reservaDTO.getFechaInicio().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("La fecha de inicio debe ser futura");
        }

        // Validar duración máxima (ejemplo: máximo 8 horas)
        if (java.time.Duration.between(reservaDTO.getFechaInicio(), reservaDTO.getFechaFin()).toHours() > 8) {
            throw new IllegalArgumentException("La reserva no puede exceder 8 horas");
        }
    }

    private void validateReservaUpdateData(ReservaDTO reservaDTO, ReservaDTO existingReserva) {
        if (reservaDTO.getFechaInicio() != null && reservaDTO.getFechaFin() != null) {
            if (reservaDTO.getFechaInicio().isAfter(reservaDTO.getFechaFin())) {
                throw new IllegalArgumentException("La fecha de inicio debe ser anterior a la fecha de fin");
            }

            if (reservaDTO.getFechaInicio().isBefore(LocalDateTime.now())) {
                throw new IllegalArgumentException("La fecha de inicio debe ser futura");
            }

            if (java.time.Duration.between(reservaDTO.getFechaInicio(), reservaDTO.getFechaFin()).toHours() > 8) {
                throw new IllegalArgumentException("La reserva no puede exceder 8 horas");
            }
        }
    }

    private boolean isRecursoDisponibleExcluyendoReserva(Long recursoId, LocalDateTime fechaInicio, LocalDateTime fechaFin, Long reservaIdExcluir) {
        List<ReservaDTO> solapadas = reservaDAO.findReservasSolapadas(recursoId, fechaInicio, fechaFin);
        return solapadas.stream().noneMatch(r -> !r.getId().equals(reservaIdExcluir));
    }
}
