package org.coworking.domain.service.impl;

import org.coworking.domain.dto.NotificacionDTO;
import org.coworking.domain.service.NotificacionService;
import org.coworking.persistence.dao.NotificacionDAO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Implementación del servicio de notificaciones
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class NotificacionServiceImpl implements NotificacionService {

    private final NotificacionDAO notificacionDAO;

    @Override
    public NotificacionDTO createNotificacion(NotificacionDTO notificacionDTO) {
        log.info("Creando nueva notificación: {}", notificacionDTO.getTipo());

        // Validar datos de la notificación
        validateNotificacionData(notificacionDTO);

        // Establecer fechas y valores por defecto
        notificacionDTO.setFechaEnvio(LocalDateTime.now());
        notificacionDTO.setLeida(false);
        notificacionDTO.setCreatedAt(LocalDateTime.now());
        notificacionDTO.setUpdatedAt(LocalDateTime.now());

        // Crear notificación
        NotificacionDTO createdNotificacion = notificacionDAO.save(notificacionDTO);
        log.info("Notificación creada exitosamente con ID: {}", createdNotificacion.getId());

        return createdNotificacion;
    }

    @Override
    @Transactional(readOnly = true)
    public NotificacionDTO getNotificacionById(Long id) {
        log.debug("Buscando notificación por ID: {}", id);

        return notificacionDAO.findById(id)
                .orElseThrow(() -> {
                    log.warn("Notificación no encontrada con ID: {}", id);
                    return new RuntimeException("Notificación no encontrada con ID: " + id);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificacionDTO> getAllNotificaciones() {
        log.debug("Obteniendo todas las notificaciones");
        return notificacionDAO.findAll();
    }

    @Override
    public NotificacionDTO updateNotificacion(Long id, NotificacionDTO notificacionDTO) {
        log.info("Actualizando notificación ID: {}", id);

        // Verificar que la notificación existe
        NotificacionDTO existingNotificacion = getNotificacionById(id);

        // Validar datos de actualización
        validateNotificacionUpdateData(notificacionDTO);

        // Actualizar fecha
        notificacionDTO.setUpdatedAt(LocalDateTime.now());

        // Actualizar
        NotificacionDTO updatedNotificacion = notificacionDAO.update(id, notificacionDTO)
                .orElseThrow(() -> new RuntimeException("Error al actualizar notificación"));

        log.info("Notificación actualizada exitosamente ID: {}", id);
        return updatedNotificacion;
    }

    @Override
    public void deleteNotificacion(Long id) {
        log.info("Eliminando notificación ID: {}", id);

        // Verificar que la notificación existe
        getNotificacionById(id);

        // Eliminar notificación
        boolean deleted = notificacionDAO.deleteById(id);
        if (!deleted) {
            throw new RuntimeException("Error al eliminar notificación con ID: " + id);
        }

        log.info("Notificación eliminada exitosamente ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificacionDTO> getNotificacionesByUsuario(Long usuarioId) {
        log.debug("Buscando notificaciones por usuario ID: {}", usuarioId);
        return notificacionDAO.findByUsuarioId(usuarioId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificacionDTO> getNotificacionesByTipo(String tipo) {
        log.debug("Buscando notificaciones por tipo: {}", tipo);

        if (tipo == null || tipo.trim().isEmpty()) {
            throw new IllegalArgumentException("El tipo de notificación no puede estar vacío");
        }

        return notificacionDAO.findByTipo(tipo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificacionDTO> getNotificacionesNoLeidasByUsuario(Long usuarioId) {
        log.debug("Buscando notificaciones no leídas por usuario ID: {}", usuarioId);
        return notificacionDAO.findByUsuarioIdAndLeidaFalse(usuarioId);
    }

    @Override
    public NotificacionDTO marcarComoLeida(Long id) {
        log.info("Marcando notificación como leída ID: {}", id);

        NotificacionDTO notificacion = getNotificacionById(id);
        notificacion.setLeida(true);
        notificacion.setUpdatedAt(LocalDateTime.now());

        return updateNotificacion(id, notificacion);
    }

    @Override
    public NotificacionDTO enviarNotificacion(Long usuarioId, String tipo, String titulo, String mensaje, String canalEnvio) {
        log.info("Enviando notificación a usuario ID: {} del tipo: {}", usuarioId, tipo);

        NotificacionDTO notificacionDTO = NotificacionDTO.builder()
                .usuarioId(usuarioId)
                .tipo(tipo)
                .titulo(titulo)
                .mensaje(mensaje)
                .canalEnvio(canalEnvio)
                .build();

        return createNotificacion(notificacionDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public long getNotificacionesNoLeidasCountByUsuario(Long usuarioId) {
        log.debug("Contando notificaciones no leídas por usuario ID: {}", usuarioId);
        return notificacionDAO.countByUsuarioIdAndLeidaFalse(usuarioId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificacionDTO> getNotificacionesRecientesByUsuario(Long usuarioId, int limit) {
        log.debug("Buscando notificaciones recientes por usuario ID: {} con límite: {}", usuarioId, limit);

        if (limit <= 0) {
            throw new IllegalArgumentException("El límite debe ser mayor a 0");
        }

        return notificacionDAO.findByUsuarioIdOrderByFechaEnvioDesc(usuarioId, limit);
    }

    @Override
    public void eliminarNotificacionesAntiguas(int diasAntiguedad) {
        log.info("Eliminando notificaciones antiguas con más de {} días", diasAntiguedad);

        if (diasAntiguedad <= 0) {
            throw new IllegalArgumentException("Los días de antigüedad deben ser mayores a 0");
        }

        LocalDateTime fechaLimite = LocalDateTime.now().minusDays(diasAntiguedad);
        int deletedCount = notificacionDAO.deleteByFechaEnvioBefore(fechaLimite);

        log.info("Se eliminaron {} notificaciones antiguas", deletedCount);
    }

    private void validateNotificacionData(NotificacionDTO notificacionDTO) {
        if (notificacionDTO.getUsuarioId() == null) {
            throw new IllegalArgumentException("El ID del usuario es obligatorio");
        }

        if (notificacionDTO.getTipo() == null || notificacionDTO.getTipo().trim().isEmpty()) {
            throw new IllegalArgumentException("El tipo de notificación es obligatorio");
        }

        if (notificacionDTO.getTitulo() == null || notificacionDTO.getTitulo().trim().isEmpty()) {
            throw new IllegalArgumentException("El título de la notificación es obligatorio");
        }

        if (notificacionDTO.getMensaje() == null || notificacionDTO.getMensaje().trim().isEmpty()) {
            throw new IllegalArgumentException("El mensaje de la notificación es obligatorio");
        }

        if (notificacionDTO.getCanalEnvio() == null || notificacionDTO.getCanalEnvio().trim().isEmpty()) {
            throw new IllegalArgumentException("El canal de envío es obligatorio");
        }

        if (notificacionDTO.getTipo().length() > 50) {
            throw new IllegalArgumentException("El tipo no puede exceder 50 caracteres");
        }

        if (notificacionDTO.getTitulo().length() > 200) {
            throw new IllegalArgumentException("El título no puede exceder 200 caracteres");
        }

        if (notificacionDTO.getMensaje().length() > 1000) {
            throw new IllegalArgumentException("El mensaje no puede exceder 1000 caracteres");
        }

        if (notificacionDTO.getCanalEnvio().length() > 20) {
            throw new IllegalArgumentException("El canal de envío no puede exceder 20 caracteres");
        }
    }

    private void validateNotificacionUpdateData(NotificacionDTO notificacionDTO) {
        if (notificacionDTO.getTipo() != null && notificacionDTO.getTipo().trim().isEmpty()) {
            throw new IllegalArgumentException("El tipo no puede estar vacío");
        }

        if (notificacionDTO.getTitulo() != null && notificacionDTO.getTitulo().trim().isEmpty()) {
            throw new IllegalArgumentException("El título no puede estar vacío");
        }

        if (notificacionDTO.getMensaje() != null && notificacionDTO.getMensaje().trim().isEmpty()) {
            throw new IllegalArgumentException("El mensaje no puede estar vacío");
        }

        if (notificacionDTO.getCanalEnvio() != null && notificacionDTO.getCanalEnvio().trim().isEmpty()) {
            throw new IllegalArgumentException("El canal de envío no puede estar vacío");
        }

        if (notificacionDTO.getTipo() != null && notificacionDTO.getTipo().length() > 50) {
            throw new IllegalArgumentException("El tipo no puede exceder 50 caracteres");
        }

        if (notificacionDTO.getTitulo() != null && notificacionDTO.getTitulo().length() > 200) {
            throw new IllegalArgumentException("El título no puede exceder 200 caracteres");
        }

        if (notificacionDTO.getMensaje() != null && notificacionDTO.getMensaje().length() > 1000) {
            throw new IllegalArgumentException("El mensaje no puede exceder 1000 caracteres");
        }

        if (notificacionDTO.getCanalEnvio() != null && notificacionDTO.getCanalEnvio().length() > 20) {
            throw new IllegalArgumentException("El canal de envío no puede exceder 20 caracteres");
        }
    }
}
