package org.coworking.persistence.dao;

import org.coworking.domain.dto.SuscripcionDTO;
import org.coworking.persistence.entity.SuscripcionEntity;
import org.coworking.persistence.mapper.SuscripcionMapper;
import org.coworking.persistence.repository.SuscripcionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * DAO para operaciones de persistencia de suscripciones
 */
@Repository
@RequiredArgsConstructor
public class SuscripcionDAO {

    private final SuscripcionRepository suscripcionRepository;
    private final SuscripcionMapper suscripcionMapper;

    /**
     * Crear una nueva suscripción
     */
    public SuscripcionDTO save(SuscripcionDTO suscripcionDTO) {
        SuscripcionEntity entity = suscripcionMapper.toEntity(suscripcionDTO);
        SuscripcionEntity savedEntity = suscripcionRepository.save(entity);
        return suscripcionMapper.toDTO(savedEntity);
    }

    /**
     * Buscar suscripción por ID
     */
    public Optional<SuscripcionDTO> findById(Long id) {
        return suscripcionRepository.findById(id)
                .map(suscripcionMapper::toDTO);
    }

    /**
     * Buscar todas las suscripciones
     */
    public List<SuscripcionDTO> findAll() {
        List<SuscripcionEntity> entities = suscripcionRepository.findAll();
        return suscripcionMapper.toDTOList(entities);
    }

    /**
     * Actualizar suscripción existente
     */
    public Optional<SuscripcionDTO> update(Long id, SuscripcionDTO suscripcionDTO) {
        return suscripcionRepository.findById(id)
                .map(existingEntity -> {
                    suscripcionMapper.updateEntityFromDTO(suscripcionDTO, existingEntity);
                    SuscripcionEntity updatedEntity = suscripcionRepository.save(existingEntity);
                    return suscripcionMapper.toDTO(updatedEntity);
                });
    }

    /**
     * Eliminar suscripción por ID
     */
    public boolean deleteById(Long id) {
        if (suscripcionRepository.existsById(id)) {
            suscripcionRepository.deleteById(id);
            return true;
        }
        return false;
    }

    /**
     * Buscar suscripciones por usuario
     */
    public List<SuscripcionDTO> findByUsuarioId(Long usuarioId) {
        List<SuscripcionEntity> entities = suscripcionRepository.findByUsuarioId(usuarioId);
        return suscripcionMapper.toDTOList(entities);
    }

    /**
     * Buscar suscripciones por tipo
     */
    public List<SuscripcionDTO> findByTipo(String tipo) {
        List<SuscripcionEntity> entities = suscripcionRepository.findByTipo(tipo);
        return suscripcionMapper.toDTOList(entities);
    }

    /**
     * Buscar suscripciones por estado
     */
    public List<SuscripcionDTO> findByEstado(String estado) {
        List<SuscripcionEntity> entities = suscripcionRepository.findByEstado(estado);
        return suscripcionMapper.toDTOList(entities);
    }

    /**
     * Buscar suscripciones activas por usuario
     */
    public List<SuscripcionDTO> findByUsuarioIdAndEstado(Long usuarioId, String estado) {
        List<SuscripcionEntity> entities = suscripcionRepository.findByUsuarioIdAndEstado(usuarioId, estado);
        return suscripcionMapper.toDTOList(entities);
    }

    /**
     * Buscar suscripciones próximas a vencer
     */
    public List<SuscripcionDTO> findByFechaFinBefore(LocalDateTime fecha) {
        List<SuscripcionEntity> entities = suscripcionRepository.findByFechaFinBefore(fecha);
        return suscripcionMapper.toDTOList(entities);
    }

    /**
     * Contar total de suscripciones
     */
    public long count() {
        return suscripcionRepository.count();
    }

    /**
     * Contar suscripciones por estado
     */
    public long countByEstado(String estado) {
        return suscripcionRepository.countByEstado(estado);
    }

    /**
     * Calcular ingresos mensuales
     */
    public BigDecimal sumPrecioMensualByEstado(String estado) {
        Double sum = suscripcionRepository.sumPrecioMensualByEstado(estado);
        return sum != null ? BigDecimal.valueOf(sum) : BigDecimal.ZERO;
    }
}
