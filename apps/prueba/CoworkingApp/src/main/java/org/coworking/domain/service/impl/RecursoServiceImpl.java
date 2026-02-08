package org.coworking.domain.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.coworking.domain.dto.RecursoDTO;
import org.coworking.domain.service.RecursoService;
import org.coworking.persistence.dao.RecursoDAO;
import org.coworking.persistence.dao.ReservaDAO;
import org.coworking.persistence.mapper.RecursoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de recursos
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class RecursoServiceImpl implements RecursoService {

    private final RecursoDAO recursoDAO;
    private final ReservaDAO reservaDAO;
    private final RecursoMapper recursoMapper;

    @Override
    public RecursoDTO createRecurso(RecursoDTO recursoDTO) {
        log.info("Creando nuevo recurso: {}", recursoDTO.getNombre());

        var entity = recursoMapper.toEntity(recursoDTO);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());

        var savedEntity = recursoDAO.save(entity);
        var result = recursoMapper.toDTO(savedEntity);

        log.info("Recurso creado exitosamente con ID: {}", result.getId());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public RecursoDTO getRecursoById(Long id) {
        log.debug("Buscando recurso con ID: {}", id);

        var entity = recursoDAO.findById(id)
                .orElseThrow(() -> new RuntimeException("Recurso no encontrado con ID: " + id));

        return recursoMapper.toDTO(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecursoDTO> getAllRecursos() {
        log.debug("Obteniendo todos los recursos");

        return recursoDAO.findAll().stream()
                .map(recursoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public RecursoDTO updateRecurso(Long id, RecursoDTO recursoDTO) {
        log.info("Actualizando recurso con ID: {}", id);

        var existingEntity = recursoDAO.findById(id)
                .orElseThrow(() -> new RuntimeException("Recurso no encontrado con ID: " + id));

        var updatedEntity = recursoMapper.toEntity(recursoDTO);
        updatedEntity.setId(id);
        updatedEntity.setCreatedAt(existingEntity.getCreatedAt());
        updatedEntity.setUpdatedAt(LocalDateTime.now());

        var savedEntity = recursoDAO.save(updatedEntity);
        var result = recursoMapper.toDTO(savedEntity);

        log.info("Recurso actualizado exitosamente ID: {}", id);
        return result;
    }

    @Override
    public void deleteRecurso(Long id) {
        log.info("Eliminando recurso con ID: {}", id);

        if (!recursoDAO.existsById(id)) {
            throw new RuntimeException("Recurso no encontrado con ID: " + id);
        }

        recursoDAO.deleteById(id);
        log.info("Recurso eliminado exitosamente ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecursoDTO> getRecursosByTipo(String tipo) {
        log.debug("Buscando recursos por tipo: {}", tipo);

        return recursoDAO.findByTipo(tipo).stream()
                .map(recursoMapper::toDTO)
                .collect(Collectors.toList());
    }


    @Override
    @Transactional(readOnly = true)
    public List<RecursoDTO> getRecursosDisponibles() {
        log.debug("Buscando recursos disponibles");

        return recursoDAO.findByDisponibleTrue().stream()
                .map(recursoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecursoDTO> getRecursosByCapacidadMinima(Integer capacidad) {
        log.debug("Buscando recursos con capacidad mínima: {}", capacidad);

        return recursoDAO.findByCapacidadGreaterThanEqual(capacidad).stream()
                .map(recursoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecursoDTO> getRecursosByPrecioHoraMaximo(BigDecimal precioMaximo) {
        log.debug("Buscando recursos con precio por hora máximo: {}", precioMaximo);

        return recursoDAO.findByPrecioPorHoraLessThanEqual(precioMaximo).stream()
                .map(recursoMapper::toDTO)
                .collect(Collectors.toList());
    }



    @Override
    @Transactional(readOnly = true)
    public List<RecursoDTO> getRecursosConReservasActivas() {
        log.debug("Buscando recursos con reservas activas");

        return recursoDAO.findConReservasActivas().stream()
                .map(recursoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public long getTotalRecursosCount() {
        return recursoDAO.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long getRecursosCountByTipo(String tipo) {
        return recursoDAO.countByTipo(tipo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecursoDTO> getRecursosMasReservados(int limit) {
        log.debug("Buscando recursos más reservados, límite: {}", limit);

        return recursoDAO.findMasReservados(limit).stream()
                .map(recursoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isRecursoDisponible(Long recursoId, LocalDateTime inicio, LocalDateTime fin) {
        log.debug("Verificando disponibilidad del recurso {} entre {} y {}", recursoId, inicio, fin);
        var solapadas = reservaDAO.findReservasSolapadas(recursoId, inicio, fin);
        return solapadas.isEmpty();
    }
}
