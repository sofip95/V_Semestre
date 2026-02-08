package org.coworking.persistence.dao;

import lombok.RequiredArgsConstructor;
import org.coworking.domain.dto.ReservaDTO;
import org.coworking.persistence.entity.ReservaEntity;
import org.coworking.persistence.mapper.ReservaMapper;
import org.coworking.persistence.repository.ReservaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * DAO para operaciones de base de datos con reservas
 */
@Repository
@RequiredArgsConstructor
public class ReservaDAO {

    private final ReservaRepository reservaRepository;
    private final ReservaMapper reservaMapper;

    /**
     * Guardar una nueva reserva
     */
    public ReservaDTO save(ReservaDTO reservaDTO) {
        ReservaEntity entity = reservaMapper.toEntity(reservaDTO);
        ReservaEntity savedEntity = reservaRepository.save(entity);
        return reservaMapper.toDTO(savedEntity);
    }

    /**
     * Buscar reserva por ID
     */
    public Optional<ReservaDTO> findById(Long id) {
        return reservaRepository.findById(id)
                .map(reservaMapper::toDTO);
    }

    /**
     * Obtener todas las reservas
     */
    public List<ReservaDTO> findAll() {
        List<ReservaEntity> entities = reservaRepository.findAll();
        return reservaMapper.toDTOList(entities);
    }

    /**
     * Actualizar reserva existente
     */
    public Optional<ReservaDTO> update(Long id, ReservaDTO reservaDTO) {
        return reservaRepository.findById(id)
                .map(existingEntity -> {
                    reservaMapper.updateEntityFromDTO(reservaDTO, existingEntity);
                    ReservaEntity updatedEntity = reservaRepository.save(existingEntity);
                    return reservaMapper.toDTO(updatedEntity);
                });
    }

    /**
     * Eliminar reserva por ID
     */
    public boolean deleteById(Long id) {
        if (reservaRepository.existsById(id)) {
            reservaRepository.deleteById(id);
            return true;
        }
        return false;
    }

    /**
     * Buscar reservas por usuario
     */
    public List<ReservaDTO> findByUsuarioId(Long usuarioId) {
        List<ReservaEntity> entities = reservaRepository.findByUsuarioEntityId(usuarioId);
        return reservaMapper.toDTOList(entities);
    }

    /**
     * Buscar reservas por recurso
     */
    public List<ReservaDTO> findByRecursoId(Long recursoId) {
        List<ReservaEntity> entities = reservaRepository.findByRecursoEntityId(recursoId);
        return reservaMapper.toDTOList(entities);
    }

    /**
     * Buscar reservas por estado
     */
    public List<ReservaDTO> findByEstado(String estado) {
        ReservaEntity.EstadoReserva estadoEnum = ReservaEntity.EstadoReserva.valueOf(estado.toUpperCase());
        List<ReservaEntity> entities = reservaRepository.findByEstado(estadoEnum);
        return reservaMapper.toDTOList(entities);
    }

    /**
     * Buscar reservas activas
     */
    public List<ReservaDTO> findReservasActivas() {
        List<ReservaEntity> entities = reservaRepository.findReservasActivas();
        return reservaMapper.toDTOList(entities);
    }

    /**
     * Buscar reservas en rango de fechas
     */
    public List<ReservaDTO> findByFechaInicioBetween(LocalDateTime start, LocalDateTime end) {
        List<ReservaEntity> entities = reservaRepository.findByFechaInicioBetween(start, end);
        return reservaMapper.toDTOList(entities);
    }

    /**
     * Buscar reservas que se solapan con un horario específico
     */
    public List<ReservaDTO> findReservasSolapadas(Long recursoId, LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        List<ReservaEntity> entities = reservaRepository.findReservasSolapadas(recursoId, fechaInicio, fechaFin);
        return reservaMapper.toDTOList(entities);
    }

    /**
     * Buscar reservas futuras
     */
    public List<ReservaDTO> findReservasFuturas() {
        List<ReservaEntity> entities = reservaRepository.findReservasFuturas(LocalDateTime.now());
        return reservaMapper.toDTOList(entities);
    }

    /**
     * Contar todas las reservas
     */
    public long count() {
        return reservaRepository.count();
    }

    /**
     * Contar reservas por usuario
     */
    public long countByUsuarioId(Long usuarioId) {
        return reservaRepository.countByUsuarioEntityId(usuarioId);
    }

    /**
     * Contar reservas por recurso
     */
    public long countByRecursoId(Long recursoId) {
        return reservaRepository.countByRecursoEntityId(recursoId);
    }
}
