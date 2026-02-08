package org.coworking.domain.service;

import org.coworking.domain.dto.SuscripcionDTO;

import java.math.BigDecimal;
import java.util.List;

/**
 * Servicio para operaciones de negocio con suscripciones
 */
public interface SuscripcionService {

    /**
     * Crear una nueva suscripción
     */
    SuscripcionDTO createSuscripcion(SuscripcionDTO suscripcionDTO);

    /**
     * Buscar suscripción por ID
     */
    SuscripcionDTO getSuscripcionById(Long id);

    /**
     * Obtener todas las suscripciones
     */
    List<SuscripcionDTO> getAllSuscripciones();

    /**
     * Actualizar suscripción existente
     */
    SuscripcionDTO updateSuscripcion(Long id, SuscripcionDTO suscripcionDTO);

    /**
     * Eliminar suscripción
     */
    void deleteSuscripcion(Long id);

    /**
     * Buscar suscripciones por usuario
     */
    List<SuscripcionDTO> getSuscripcionesByUsuario(Long usuarioId);

    /**
     * Buscar suscripciones por tipo
     */
    List<SuscripcionDTO> getSuscripcionesByTipo(String tipo);

    /**
     * Buscar suscripciones por estado
     */
    List<SuscripcionDTO> getSuscripcionesByEstado(String estado);

    /**
     * Buscar suscripciones activas por usuario
     */
    List<SuscripcionDTO> getSuscripcionesActivasByUsuario(Long usuarioId);

    /**
     * Cancelar suscripción
     */
    SuscripcionDTO cancelarSuscripcion(Long id);

    /**
     * Suspender suscripción
     */
    SuscripcionDTO suspenderSuscripcion(Long id);

    /**
     * Reactivar suscripción
     */
    SuscripcionDTO reactivarSuscripcion(Long id);

    /**
     * Renovar suscripción
     */
    SuscripcionDTO renovarSuscripcion(Long id);

    /**
     * Cambiar tipo de suscripción
     */
    SuscripcionDTO cambiarTipoSuscripcion(Long id, String nuevoTipo, BigDecimal nuevoPrecio);

    /**
     * Verificar si usuario tiene suscripción activa
     */
    boolean tieneSuscripcionActiva(Long usuarioId);

    /**
     * Obtener suscripción activa de usuario
     */
    SuscripcionDTO getSuscripcionActivaByUsuario(Long usuarioId);

    /**
     * Calcular costo de renovación
     */
    BigDecimal calcularCostoRenovacion(Long id);

    /**
     * Obtener suscripciones próximas a vencer
     */
    List<SuscripcionDTO> getSuscripcionesProximasAVencer(int dias);

    /**
     * Obtener estadísticas de suscripciones
     */
    long getTotalSuscripciones();

    /**
     * Obtener estadísticas de suscripciones activas
     */
    long getTotalSuscripcionesActivas();

    /**
     * Obtener ingresos mensuales por suscripciones
     */
    BigDecimal getIngresosMensuales();
}
