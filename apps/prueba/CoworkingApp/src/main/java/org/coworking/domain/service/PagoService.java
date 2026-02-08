package org.coworking.domain.service;

import org.coworking.domain.dto.PagoDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio para operaciones de negocio con pagos
 */
public interface PagoService {

    /**
     * Crear un nuevo pago
     */
    PagoDTO createPago(PagoDTO pagoDTO);

    /**
     * Buscar pago por ID
     */
    PagoDTO getPagoById(Long id);

    /**
     * Obtener todos los pagos
     */
    List<PagoDTO> getAllPagos();

    /**
     * Actualizar pago existente
     */
    PagoDTO updatePago(Long id, PagoDTO pagoDTO);

    /**
     * Eliminar pago
     */
    void deletePago(Long id);

    /**
     * Buscar pagos por usuario
     */
    List<PagoDTO> getPagosByUsuario(Long usuarioId);

    /**
     * Buscar pagos por reserva
     */
    List<PagoDTO> getPagosByReserva(Long reservaId);

    /**
     * Buscar pagos por estado
     */
    List<PagoDTO> getPagosByEstado(String estado);

    /**
     * Buscar pagos por método de pago
     */
    List<PagoDTO> getPagosByMetodoPago(String metodoPago);

    /**
     * Buscar pagos en rango de fechas
     */
    List<PagoDTO> getPagosByFechaRange(LocalDateTime start, LocalDateTime end);

    /**
     * Buscar pagos por monto mayor a
     */
    List<PagoDTO> getPagosByMontoGreaterThan(BigDecimal monto);

    /**
     * Buscar pagos por referencia externa
     */
    List<PagoDTO> getPagosByReferenciaExterna(String referenciaExterna);

    /**
     * Buscar pagos pendientes
     */
    List<PagoDTO> getPagosPendientes();

    /**
     * Procesar pago (simular procesamiento)
     */
    PagoDTO procesarPago(Long id);

    /**
     * Cancelar pago
     */
    PagoDTO cancelarPago(Long id);

    /**
     * Reembolsar pago
     */
    PagoDTO reembolsarPago(Long id);

    /**
     * Obtener total de pagos
     */
    long getTotalPagosCount();

    /**
     * Obtener conteo de pagos por usuario
     */
    long getPagosCountByUsuario(Long usuarioId);

    /**
     * Obtener suma total de pagos por usuario
     */
    BigDecimal getTotalPagosByUsuario(Long usuarioId);

    /**
     * Obtener suma total de pagos en un rango de fechas
     */
    BigDecimal getTotalPagosByFechaRange(LocalDateTime start, LocalDateTime end);

    /**
     * Obtener conteo de pagos por estado
     */
    long getPagosCountByEstado(String estado);

    /**
     * Obtener conteo de pagos por método de pago
     */
    long getPagosCountByMetodoPago(String metodoPago);
}
