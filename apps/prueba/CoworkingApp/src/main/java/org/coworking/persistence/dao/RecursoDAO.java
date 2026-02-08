package org.coworking.persistence.dao;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.coworking.persistence.entity.RecursoEntity;
import org.coworking.persistence.repository.RecursoRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * DAO para operaciones de acceso a datos de recursos
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class RecursoDAO {

    private final RecursoRepository recursoRepository;

    public RecursoEntity save(RecursoEntity recurso) {
        log.debug("Guardando recurso: {}", recurso.getNombre());
        return recursoRepository.save(recurso);
    }

    public Optional<RecursoEntity> findById(Long id) {
        log.debug("Buscando recurso con ID: {}", id);
        return recursoRepository.findById(id);
    }

    public List<RecursoEntity> findAll() {
        log.debug("Obteniendo todos los recursos");
        return recursoRepository.findAll();
    }

    public boolean existsById(Long id) {
        return recursoRepository.existsById(id);
    }

    public void deleteById(Long id) {
        log.debug("Eliminando recurso con ID: {}", id);
        recursoRepository.deleteById(id);
    }

    public List<RecursoEntity> findByTipo(String tipo) {
        log.debug("Buscando recursos por tipo: {}", tipo);
        return recursoRepository.findByTipo(tipo);
    }



    public List<RecursoEntity> findByDisponibleTrue() {
        log.debug("Buscando recursos disponibles");
        return recursoRepository.findByDisponibleTrue();
    }

    public List<RecursoEntity> findByCapacidadGreaterThanEqual(Integer capacidad) {
        log.debug("Buscando recursos con capacidad mínima: {}", capacidad);
        return recursoRepository.findByCapacidadGreaterThanEqual(capacidad);
    }

    public List<RecursoEntity> findByPrecioPorHoraLessThanEqual(BigDecimal precioMaximo) {
        log.debug("Buscando recursos con precio por hora máximo: {}", precioMaximo);
        return recursoRepository.findByPrecioPorHoraLessThanEqual(precioMaximo);
    }


    public List<RecursoEntity> findConReservasActivas() {
        log.debug("Buscando recursos con reservas activas");
        return recursoRepository.findConReservasActivas();
    }

    public long count() {
        return recursoRepository.count();
    }

    public long countByTipo(String tipo) {
        return recursoRepository.countByTipo(tipo);
    }

    public List<RecursoEntity> findMasReservados(int limit) {
        log.debug("Buscando recursos más reservados, límite: {}", limit);
        return recursoRepository.findMasReservados(limit);
    }
}
