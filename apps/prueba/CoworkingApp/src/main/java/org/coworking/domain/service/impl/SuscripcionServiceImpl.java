package org.coworking.domain.service.impl;

import org.coworking.domain.dto.SuscripcionDTO;
import org.coworking.domain.service.SuscripcionService;
import org.coworking.persistence.dao.SuscripcionDAO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Implementación del servicio de suscripciones
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class SuscripcionServiceImpl implements SuscripcionService {

    private final SuscripcionDAO suscripcionDAO;

    @Override
    public SuscripcionDTO createSuscripcion(SuscripcionDTO suscripcionDTO) {
        log.info("Creando nueva suscripción para usuario: {}", suscripcionDTO.getId());

        // Validar datos de la suscripción
        validateSuscripcionData(suscripcionDTO);

        // Establecer fechas y valores por defecto
        suscripcionDTO.setEstado("ACTIVA");
        suscripcionDTO.setFechaInicio(LocalDateTime.now());
        suscripcionDTO.setFechaFin(LocalDateTime.now().plusMonths(1));
        suscripcionDTO.setCreatedAt(LocalDateTime.now());
        suscripcionDTO.setUpdatedAt(LocalDateTime.now());

        // Crear suscripción
        SuscripcionDTO createdSuscripcion = suscripcionDAO.save(suscripcionDTO);
        log.info("Suscripción creada exitosamente con ID: {}", createdSuscripcion.getId());

        return createdSuscripcion;
    }

    @Override
    @Transactional(readOnly = true)
    public SuscripcionDTO getSuscripcionById(Long id) {
        log.debug("Buscando suscripción por ID: {}", id);

        return suscripcionDAO.findById(id)
                .orElseThrow(() -> {
                    log.warn("Suscripción no encontrada con ID: {}", id);
                    return new RuntimeException("Suscripción no encontrada con ID: " + id);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public List<SuscripcionDTO> getAllSuscripciones() {
        log.debug("Obteniendo todas las suscripciones");
        return suscripcionDAO.findAll();
    }

    @Override
    public SuscripcionDTO updateSuscripcion(Long id, SuscripcionDTO suscripcionDTO) {
        log.info("Actualizando suscripción ID: {}", id);

        // Verificar que la suscripción existe
        SuscripcionDTO existingSuscripcion = getSuscripcionById(id);

        // Validar datos de actualización
        validateSuscripcionUpdateData(suscripcionDTO);

        // Actualizar fecha
        suscripcionDTO.setUpdatedAt(LocalDateTime.now());

        // Actualizar
        SuscripcionDTO updatedSuscripcion = suscripcionDAO.update(id, suscripcionDTO)
                .orElseThrow(() -> new RuntimeException("Error al actualizar suscripción"));

        log.info("Suscripción actualizada exitosamente ID: {}", id);
        return updatedSuscripcion;
    }

    @Override
    public void deleteSuscripcion(Long id) {
        log.info("Eliminando suscripción ID: {}", id);

        // Verificar que la suscripción existe
        getSuscripcionById(id);

        // Eliminar suscripción
        boolean deleted = suscripcionDAO.deleteById(id);
        if (!deleted) {
            throw new RuntimeException("Error al eliminar suscripción con ID: " + id);
        }

        log.info("Suscripción eliminada exitosamente ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SuscripcionDTO> getSuscripcionesByUsuario(Long usuarioId) {
        log.debug("Buscando suscripciones por usuario ID: {}", usuarioId);
        return suscripcionDAO.findByUsuarioId(usuarioId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SuscripcionDTO> getSuscripcionesByTipo(String tipo) {
        log.debug("Buscando suscripciones por tipo: {}", tipo);

        if (tipo == null || tipo.trim().isEmpty()) {
            throw new IllegalArgumentException("El tipo de suscripción no puede estar vacío");
        }

        return suscripcionDAO.findByTipo(tipo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SuscripcionDTO> getSuscripcionesByEstado(String estado) {
        log.debug("Buscando suscripciones por estado: {}", estado);

        if (estado == null || estado.trim().isEmpty()) {
            throw new IllegalArgumentException("El estado de suscripción no puede estar vacío");
        }

        return suscripcionDAO.findByEstado(estado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SuscripcionDTO> getSuscripcionesActivasByUsuario(Long usuarioId) {
        log.debug("Buscando suscripciones activas por usuario ID: {}", usuarioId);
        return suscripcionDAO.findByUsuarioIdAndEstado(usuarioId, "ACTIVA");
    }

    @Override
    public SuscripcionDTO cancelarSuscripcion(Long id) {
        log.info("Cancelando suscripción ID: {}", id);

        SuscripcionDTO suscripcion = getSuscripcionById(id);
        suscripcion.setEstado("CANCELADA");
        suscripcion.setUpdatedAt(LocalDateTime.now());

        return updateSuscripcion(id, suscripcion);
    }

    @Override
    public SuscripcionDTO suspenderSuscripcion(Long id) {
        log.info("Suspendiendo suscripción ID: {}", id);

        SuscripcionDTO suscripcion = getSuscripcionById(id);
        suscripcion.setEstado("SUSPENDIDA");
        suscripcion.setUpdatedAt(LocalDateTime.now());

        return updateSuscripcion(id, suscripcion);
    }

    @Override
    public SuscripcionDTO reactivarSuscripcion(Long id) {
        log.info("Reactivando suscripción ID: {}", id);

        SuscripcionDTO suscripcion = getSuscripcionById(id);
        suscripcion.setEstado("ACTIVA");
        suscripcion.setUpdatedAt(LocalDateTime.now());

        return updateSuscripcion(id, suscripcion);
    }

    @Override
    public SuscripcionDTO renovarSuscripcion(Long id) {
        log.info("Renovando suscripción ID: {}", id);

        SuscripcionDTO suscripcion = getSuscripcionById(id);

        if (!"ACTIVA".equals(suscripcion.getEstado())) {
            throw new IllegalStateException("Solo se pueden renovar suscripciones activas");
        }

        // Extender la fecha de fin por un mes
        suscripcion.setFechaFin(suscripcion.getFechaFin().plusMonths(1));
        suscripcion.setUpdatedAt(LocalDateTime.now());

        return updateSuscripcion(id, suscripcion);
    }

    @Override
    public SuscripcionDTO cambiarTipoSuscripcion(Long id, String nuevoTipo, BigDecimal nuevoPrecio) {
        log.info("Cambiando tipo de suscripción ID: {} a tipo: {}", id, nuevoTipo);

        SuscripcionDTO suscripcion = getSuscripcionById(id);
        suscripcion.setTipo(nuevoTipo);
        suscripcion.setPrecioMensual(nuevoPrecio);
        suscripcion.setUpdatedAt(LocalDateTime.now());

        return updateSuscripcion(id, suscripcion);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean tieneSuscripcionActiva(Long usuarioId) {
        log.debug("Verificando si usuario {} tiene suscripción activa", usuarioId);
        List<SuscripcionDTO> suscripcionesActivas = getSuscripcionesActivasByUsuario(usuarioId);
        return !suscripcionesActivas.isEmpty();
    }

    @Override
    @Transactional(readOnly = true)
    public SuscripcionDTO getSuscripcionActivaByUsuario(Long usuarioId) {
        log.debug("Obteniendo suscripción activa de usuario {}", usuarioId);

        List<SuscripcionDTO> suscripcionesActivas = getSuscripcionesActivasByUsuario(usuarioId);
        if (suscripcionesActivas.isEmpty()) {
            throw new RuntimeException("El usuario no tiene suscripción activa");
        }

        // Retornar la primera suscripción activa (asumiendo que un usuario solo tiene una)
        return suscripcionesActivas.get(0);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calcularCostoRenovacion(Long id) {
        log.debug("Calculando costo de renovación para suscripción ID: {}", id);

        SuscripcionDTO suscripcion = getSuscripcionById(id);
        return suscripcion.getPrecioMensual();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SuscripcionDTO> getSuscripcionesProximasAVencer(int dias) {
        log.debug("Buscando suscripciones próximas a vencer en {} días", dias);

        if (dias <= 0) {
            throw new IllegalArgumentException("Los días deben ser mayores a 0");
        }

        LocalDateTime fechaLimite = LocalDateTime.now().plusDays(dias);
        return suscripcionDAO.findByFechaFinBefore(fechaLimite);
    }

    @Override
    @Transactional(readOnly = true)
    public long getTotalSuscripciones() {
        log.debug("Contando total de suscripciones");
        return suscripcionDAO.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long getTotalSuscripcionesActivas() {
        log.debug("Contando suscripciones activas");
        return suscripcionDAO.countByEstado("ACTIVA");
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getIngresosMensuales() {
        log.debug("Calculando ingresos mensuales por suscripciones");
        BigDecimal ingresos = suscripcionDAO.sumPrecioMensualByEstado("ACTIVA");
        return ingresos != null ? ingresos : BigDecimal.ZERO;
    }

    private void validateSuscripcionData(SuscripcionDTO suscripcionDTO) {
        if (suscripcionDTO.getId() == null) {
            throw new IllegalArgumentException("El ID del usuario es obligatorio");
        }

        if (suscripcionDTO.getTipo() == null || suscripcionDTO.getTipo().trim().isEmpty()) {
            throw new IllegalArgumentException("El tipo de suscripción es obligatorio");
        }

        if (suscripcionDTO.getPrecioMensual() == null || suscripcionDTO.getPrecioMensual().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio mensual debe ser mayor a 0");
        }


        if (suscripcionDTO.getTipo().length() > 20) {
            throw new IllegalArgumentException("El tipo no puede exceder 20 caracteres");
        }

        if (suscripcionDTO.getEstado() != null && suscripcionDTO.getEstado().length() > 15) {
            throw new IllegalArgumentException("El estado no puede exceder 15 caracteres");
        }

    }

    private void validateSuscripcionUpdateData(SuscripcionDTO suscripcionDTO) {
        if (suscripcionDTO.getTipo() != null && suscripcionDTO.getTipo().trim().isEmpty()) {
            throw new IllegalArgumentException("El tipo no puede estar vacío");
        }

        if (suscripcionDTO.getEstado() != null && suscripcionDTO.getEstado().trim().isEmpty()) {
            throw new IllegalArgumentException("El estado no puede estar vacío");
        }

        if (suscripcionDTO.getPrecioMensual() != null && suscripcionDTO.getPrecioMensual().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio mensual debe ser mayor a 0");
        }


        if (suscripcionDTO.getTipo() != null && suscripcionDTO.getTipo().length() > 20) {
            throw new IllegalArgumentException("El tipo no puede exceder 20 caracteres");
        }

        if (suscripcionDTO.getEstado() != null && suscripcionDTO.getEstado().length() > 15) {
            throw new IllegalArgumentException("El estado no puede exceder 15 caracteres");
        }

    }
}
