package org.coworking.domain.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.coworking.domain.dto.PagoDTO;
import org.coworking.domain.service.PagoService;
import org.coworking.persistence.dao.PagoDAO;
import org.coworking.persistence.entity.PagoEntity;
import org.coworking.persistence.mapper.PagoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de pagos
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PagoServiceImpl implements PagoService {

    private final PagoDAO pagoDAO;
    private final PagoMapper pagoMapper;

    @Override
    public PagoDTO createPago(PagoDTO pagoDTO) {
        log.info("Creando nuevo pago: {}", pagoDTO.getMonto());

        var entity = pagoMapper.toEntity(pagoDTO);
        var savedEntity = pagoDAO.save(entity);
        var result = pagoMapper.toDTO(savedEntity);

        log.info("Pago creado exitosamente con ID: {}", result.getId());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public PagoDTO getPagoById(Long id) {
        log.debug("Buscando pago con ID: {}", id);

        var entity = pagoDAO.findById(id)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado con ID: " + id));

        return pagoMapper.toDTO(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PagoDTO> getAllPagos() {
        log.debug("Obteniendo todos los pagos");

        return pagoDAO.findAll().stream()
                .map(pagoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public PagoDTO updatePago(Long id, PagoDTO pagoDTO) {
        log.info("Actualizando pago con ID: {}", id);

        var existingEntity = pagoDAO.findById(id)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado con ID: " + id));

        var updatedEntity = pagoMapper.toEntity(pagoDTO);
        updatedEntity.setId(id);

        var savedEntity = pagoDAO.save(updatedEntity);
        var result = pagoMapper.toDTO(savedEntity);

        log.info("Pago actualizado exitosamente ID: {}", id);
        return result;
    }

    @Override
    public void deletePago(Long id) {
        log.info("Eliminando pago con ID: {}", id);

        if (!pagoDAO.existsById(id)) {
            throw new RuntimeException("Pago no encontrado con ID: " + id);
        }

        pagoDAO.deleteById(id);
        log.info("Pago eliminado exitosamente ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PagoDTO> getPagosByUsuario(Long usuarioId) {
        log.debug("Buscando pagos por usuario: {}", usuarioId);

        return pagoDAO.findByUsuarioId(usuarioId).stream()
                .map(pagoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PagoDTO> getPagosByReserva(Long reservaId) {
        log.debug("Buscando pagos por reserva: {}", reservaId);

        return pagoDAO.findByReservaId(reservaId).stream()
                .map(pagoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PagoDTO> getPagosByEstado(String estado) {
        log.debug("Buscando pagos por estado: {}", estado);

        return pagoDAO.findByEstado(estado).stream()
                .map(pagoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PagoDTO> getPagosByMetodoPago(String metodoPago) {
        log.debug("Buscando pagos por método de pago: {}", metodoPago);

        return pagoDAO.findByMetodoPago(metodoPago).stream()
                .map(pagoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PagoDTO> getPagosByFechaRange(LocalDateTime start, LocalDateTime end) {
        log.debug("Buscando pagos entre {} y {}", start, end);

        return pagoDAO.findByFechaPagoBetween(start, end).stream()
                .map(pagoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PagoDTO> getPagosByMontoGreaterThan(BigDecimal monto) {
        log.debug("Buscando pagos con monto mayor a: {}", monto);

        return pagoDAO.findByMontoGreaterThan(monto).stream()
                .map(pagoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PagoDTO> getPagosByReferenciaExterna(String referenciaExterna) {
        log.debug("Buscando pagos por referencia externa: {}", referenciaExterna);

        return pagoDAO.findByReferenciaExterna(referenciaExterna).stream()
                .map(pagoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PagoDTO> getPagosPendientes() {
        log.debug("Buscando pagos pendientes");

        return pagoDAO.findByEstado("PENDIENTE").stream()
                .map(pagoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public PagoDTO procesarPago(Long id) {
        log.info("Procesando pago con ID: {}", id);

        var entity = pagoDAO.findById(id)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado con ID: " + id));

        // Simular procesamiento
        entity.setEstado(PagoEntity.EstadoPago.COMPLETADO);
        entity.setFechaPago(LocalDateTime.now());

        var savedEntity = pagoDAO.save(entity);
        var result = pagoMapper.toDTO(savedEntity);

        log.info("Pago procesado exitosamente ID: {}", id);
        return result;
    }

    @Override
    public PagoDTO cancelarPago(Long id) {
        log.info("Cancelando pago con ID: {}", id);

        var entity = pagoDAO.findById(id)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado con ID: " + id));

        entity.setEstado(PagoEntity.EstadoPago.FALLIDO);

        var savedEntity = pagoDAO.save(entity);
        var result = pagoMapper.toDTO(savedEntity);

        log.info("Pago cancelado exitosamente ID: {}", id);
        return result;
    }

    @Override
    public PagoDTO reembolsarPago(Long id) {
        log.info("Reembolsando pago con ID: {}", id);

        var entity = pagoDAO.findById(id)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado con ID: " + id));

        entity.setEstado(PagoEntity.EstadoPago.REEMBOLSADO);

        var savedEntity = pagoDAO.save(entity);
        var result = pagoMapper.toDTO(savedEntity);

        log.info("Pago reembolsado exitosamente ID: {}", id);
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public long getTotalPagosCount() {
        return pagoDAO.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long getPagosCountByUsuario(Long usuarioId) {
        return pagoDAO.countByUsuarioId(usuarioId);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalPagosByUsuario(Long usuarioId) {
        return pagoDAO.sumMontoByUsuarioId(usuarioId);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalPagosByFechaRange(LocalDateTime start, LocalDateTime end) {
        return pagoDAO.sumMontoByFechaPagoBetween(start, end);
    }

    @Override
    @Transactional(readOnly = true)
    public long getPagosCountByEstado(String estado) {
        return pagoDAO.countByEstado(estado);
    }

    @Override
    @Transactional(readOnly = true)
    public long getPagosCountByMetodoPago(String metodoPago) {
        return pagoDAO.countByMetodoPago(metodoPago);
    }
}
