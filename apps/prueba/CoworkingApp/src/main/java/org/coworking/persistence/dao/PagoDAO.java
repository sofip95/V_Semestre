package org.coworking.persistence.dao;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.coworking.persistence.entity.PagoEntity;
import org.coworking.persistence.repository.PagoRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * DAO para operaciones de base de datos con pagos
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class PagoDAO {

    private final PagoRepository pagoRepository;

    public PagoEntity save(PagoEntity pago) {
        log.debug("Guardando pago: {}", pago.getId());
        return pagoRepository.save(pago);
    }

    public Optional<PagoEntity> findById(Long id) {
        log.debug("Buscando pago con ID: {}", id);
        return pagoRepository.findById(id);
    }

    public List<PagoEntity> findAll() {
        log.debug("Obteniendo todos los pagos");
        return pagoRepository.findAll();
    }

    public boolean existsById(Long id) {
        return pagoRepository.existsById(id);
    }

    public void deleteById(Long id) {
        log.debug("Eliminando pago con ID: {}", id);
        pagoRepository.deleteById(id);
    }

    public List<PagoEntity> findByUsuarioId(Long usuarioId) {
        log.debug("Buscando pagos por usuario: {}", usuarioId);
        return pagoRepository.findByUsuarioId_Id(usuarioId);
    }

    public List<PagoEntity> findByReservaId(Long reservaId) {
        log.debug("Buscando pagos por reserva: {}", reservaId);
        return pagoRepository.findByReservaEntity_Id(reservaId);
    }

    public List<PagoEntity> findByEstado(String estado) {
        log.debug("Buscando pagos por estado: {}", estado);
        return pagoRepository.findByEstado(estado);
    }

    public List<PagoEntity> findByMetodoPago(String metodoPago) {
        log.debug("Buscando pagos por método de pago: {}", metodoPago);
        return pagoRepository.findByMetodoPago(metodoPago);
    }

    public List<PagoEntity> findByFechaPagoBetween(LocalDateTime start, LocalDateTime end) {
        log.debug("Buscando pagos entre {} y {}", start, end);
        return pagoRepository.findByFechaPagoBetween(start, end);
    }

    public List<PagoEntity> findByMontoGreaterThan(BigDecimal monto) {
        log.debug("Buscando pagos con monto mayor a: {}", monto);
        return pagoRepository.findByMontoGreaterThan(monto);
    }

    public List<PagoEntity> findByReferenciaExterna(String referenciaExterna) {
        log.debug("Buscando pagos por referencia externa: {}", referenciaExterna);
        return pagoRepository.findByReferenciaExterna(referenciaExterna);
    }

    public long count() {
        return pagoRepository.count();
    }

    public long countByUsuarioId(Long usuarioId) {
        return pagoRepository.countByUsuarioId_Id(usuarioId);
    }

    public BigDecimal sumMontoByUsuarioId(Long usuarioId) {
        return pagoRepository.sumMontoByUsuarioId(usuarioId);
    }

    public BigDecimal sumMontoByFechaPagoBetween(LocalDateTime start, LocalDateTime end) {
        return pagoRepository.sumMontoByFechaPagoBetween(start, end);
    }

    public long countByEstado(String estado) {
        return pagoRepository.countByEstado(estado);
    }

    public long countByMetodoPago(String metodoPago) {
        return pagoRepository.countByMetodoPago(metodoPago);
    }
}
