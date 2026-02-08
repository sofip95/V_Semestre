package org.coworking.persistence.dao;

import org.coworking.domain.dto.NotificacionDTO;
import org.coworking.persistence.entity.NotificacionEntity;
import org.coworking.persistence.mapper.NotificacionMapper;
import org.coworking.persistence.repository.NotificacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * DAO para operaciones de persistencia de notificaciones
 */
@Repository
@RequiredArgsConstructor
public class NotificacionDAO {

    private final NotificacionRepository notificacionRepository;
    private final NotificacionMapper notificacionMapper;

    /**
     * Crear una nueva notificación
     */
    public NotificacionDTO save(NotificacionDTO notificacionDTO) {
        NotificacionEntity entity = notificacionMapper.toEntity(notificacionDTO);
        NotificacionEntity savedEntity = notificacionRepository.save(entity);
        return notificacionMapper.toDTO(savedEntity);
    }

    /**
     * Buscar notificación por ID
     */
    public Optional<NotificacionDTO> findById(Long id) {
        return notificacionRepository.findById(id)
                .map(notificacionMapper::toDTO);
    }

    /**
     * Buscar todas las notificaciones
     */
    public List<NotificacionDTO> findAll() {
        List<NotificacionEntity> entities = notificacionRepository.findAll();
        return notificacionMapper.toDTOList(entities);
    }

    /**
     * Actualizar notificación existente
     */
    public Optional<NotificacionDTO> update(Long id, NotificacionDTO notificacionDTO) {
        return notificacionRepository.findById(id)
                .map(existingEntity -> {
                    notificacionMapper.updateEntityFromDTO(notificacionDTO, existingEntity);
                    NotificacionEntity updatedEntity = notificacionRepository.save(existingEntity);
                    return notificacionMapper.toDTO(updatedEntity);
                });
    }

    /**
     * Eliminar notificación por ID
     */
    public boolean deleteById(Long id) {
        if (notificacionRepository.existsById(id)) {
            notificacionRepository.deleteById(id);
            return true;
        }
        return false;
    }

    /**
     * Buscar notificaciones por usuario
     */
    public List<NotificacionDTO> findByUsuarioId(Long usuarioId) {
        List<NotificacionEntity> entities = notificacionRepository.findByUsuarioId(usuarioId);
        return notificacionMapper.toDTOList(entities);
    }

    /**
     * Buscar notificaciones por tipo
     */
    public List<NotificacionDTO> findByTipo(String tipo) {
        List<NotificacionEntity> entities = notificacionRepository.findByTipo(tipo);
        return notificacionMapper.toDTOList(entities);
    }

    /**
     * Buscar notificaciones por usuario y no leídas
     */
    public List<NotificacionDTO> findByUsuarioIdAndLeidaFalse(Long usuarioId) {
        List<NotificacionEntity> entities = notificacionRepository.findByUsuarioIdAndNoLeida(usuarioId);
        return notificacionMapper.toDTOList(entities);
    }

    /**
     * Contar notificaciones no leídas por usuario
     */
    public long countByUsuarioIdAndLeidaFalse(Long usuarioId) {
        return notificacionRepository.countByUsuarioIdAndEstadoNoLeida(usuarioId);
    }

    /**
     * Buscar notificaciones por usuario ordenadas por fecha de envío descendente
     */
    public List<NotificacionDTO> findByUsuarioIdOrderByFechaEnvioDesc(Long usuarioId, int limit) {
        List<NotificacionEntity> entities = notificacionRepository.findByUsuarioIdOrderByFechaEnvioDesc(usuarioId);
        List<NotificacionDTO> dtos = notificacionMapper.toDTOList(entities);
        return dtos.size() > limit ? dtos.subList(0, limit) : dtos;
    }

    /**
     * Eliminar notificaciones anteriores a una fecha
     */
    public int deleteByFechaEnvioBefore(LocalDateTime fecha) {
        return notificacionRepository.deleteByFechaEnvioBefore(fecha);
    }
}
