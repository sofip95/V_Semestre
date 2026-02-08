package org.coworking.domain.service;

import org.coworking.domain.dto.NotificacionDTO;

import java.util.List;

/**
 * Servicio para operaciones de negocio con notificaciones
 */
public interface NotificacionService {

    /**
     * Crear una nueva notificación
     */
    NotificacionDTO createNotificacion(NotificacionDTO notificacionDTO);

    /**
     * Buscar notificación por ID
     */
    NotificacionDTO getNotificacionById(Long id);

    /**
     * Obtener todas las notificaciones
     */
    List<NotificacionDTO> getAllNotificaciones();

    /**
     * Actualizar notificación existente
     */
    NotificacionDTO updateNotificacion(Long id, NotificacionDTO notificacionDTO);

    /**
     * Eliminar notificación
     */
    void deleteNotificacion(Long id);

    /**
     * Buscar notificaciones por usuario
     */
    List<NotificacionDTO> getNotificacionesByUsuario(Long usuarioId);

    /**
     * Buscar notificaciones por tipo
     */
    List<NotificacionDTO> getNotificacionesByTipo(String tipo);

    /**
     * Buscar notificaciones no leídas por usuario
     */
    List<NotificacionDTO> getNotificacionesNoLeidasByUsuario(Long usuarioId);

    /**
     * Marcar notificación como leída
     */
    NotificacionDTO marcarComoLeida(Long id);

    /**
     * Enviar notificación a usuario
     */
    NotificacionDTO enviarNotificacion(Long usuarioId, String tipo, String titulo, String mensaje, String canalEnvio);

    /**
     * Obtener conteo de notificaciones no leídas por usuario
     */
    long getNotificacionesNoLeidasCountByUsuario(Long usuarioId);

    /**
     * Obtener notificaciones recientes por usuario
     */
    List<NotificacionDTO> getNotificacionesRecientesByUsuario(Long usuarioId, int limit);

    /**
     * Eliminar notificaciones antiguas
     */
    void eliminarNotificacionesAntiguas(int diasAntiguedad);
}
