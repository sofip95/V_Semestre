package org.coworking.presentation;

import org.coworking.domain.dto.NotificacionDTO;
import org.coworking.domain.service.NotificacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para operaciones de notificaciones
 */
@RestController
@RequestMapping("/api/v1/notificaciones")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Notificaciones", description = "Operaciones CRUD para gestión de notificaciones")
@CrossOrigin(origins = "*")
public class NotificacionController {

    private final NotificacionService notificacionService;

    /**
     * Crear una nueva notificación
     */
    @PostMapping
    @Operation(
            summary = "Crear nueva notificación",
            description = "Crea una nueva notificación en el sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Notificación creada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = NotificacionDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = String.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Error interno del servidor"
            )
    })
    public ResponseEntity<NotificacionDTO> createNotificacion(
            @Parameter(description = "Datos de la notificación a crear", required = true)
            @RequestBody NotificacionDTO notificacionDTO
    ) {
        log.info("POST /api/v1/notificaciones - Creando notificación: {}", notificacionDTO.getTipo());

        try {
            NotificacionDTO createdNotificacion = notificacionService.createNotificacion(notificacionDTO);
            log.info("Notificación creada exitosamente con ID: {}", createdNotificacion.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(createdNotificacion);
        } catch (IllegalArgumentException e) {
            log.warn("Error de validación al crear notificación: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Obtener notificación por ID
     */
    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar notificación por ID",
            description = "Obtiene la información completa de una notificación"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Notificación encontrada",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = NotificacionDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Notificación no encontrada"
            )
    })
    public ResponseEntity<NotificacionDTO> getNotificacionById(
            @Parameter(description = "ID de la notificación", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.debug("GET /api/v1/notificaciones/{} - Buscando notificación", id);

        try {
            NotificacionDTO notificacion = notificacionService.getNotificacionById(id);
            return ResponseEntity.ok(notificacion);
        } catch (RuntimeException e) {
            log.warn("Notificación no encontrada con ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtener todas las notificaciones
     */
    @GetMapping
    @Operation(
            summary = "Listar todas las notificaciones",
            description = "Obtiene la lista completa de notificaciones"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Lista de notificaciones obtenida exitosamente",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = NotificacionDTO.class)
            )
    )
    public ResponseEntity<List<NotificacionDTO>> getAllNotificaciones() {
        log.debug("GET /api/v1/notificaciones - Obteniendo todas las notificaciones");

        List<NotificacionDTO> notificaciones = notificacionService.getAllNotificaciones();
        log.debug("Se encontraron {} notificaciones", notificaciones.size());
        return ResponseEntity.ok(notificaciones);
    }

    /**
     * Actualizar notificación existente
     */
    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar notificación",
            description = "Actualiza la información de una notificación existente"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Notificación actualizada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = NotificacionDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Notificación no encontrada"
            )
    })
    public ResponseEntity<NotificacionDTO> updateNotificacion(
            @Parameter(description = "ID de la notificación a actualizar", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Datos a actualizar de la notificación", required = true)
            @RequestBody NotificacionDTO notificacionDTO
    ) {
        log.info("PUT /api/v1/notificaciones/{} - Actualizando notificación", id);

        try {
            NotificacionDTO updatedNotificacion = notificacionService.updateNotificacion(id, notificacionDTO);
            log.info("Notificación actualizada exitosamente ID: {}", id);
            return ResponseEntity.ok(updatedNotificacion);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("no encontrada")) {
                log.warn("Notificación no encontrada para actualizar ID: {}", id);
                return ResponseEntity.notFound().build();
            }
            log.warn("Error al actualizar notificación ID {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Eliminar notificación
     */
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar notificación",
            description = "Elimina una notificación del sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Notificación eliminada exitosamente"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Notificación no encontrada"
            )
    })
    public ResponseEntity<Void> deleteNotificacion(
            @Parameter(description = "ID de la notificación a eliminar", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.info("DELETE /api/v1/notificaciones/{} - Eliminando notificación", id);

        try {
            notificacionService.deleteNotificacion(id);
            log.info("Notificación eliminada exitosamente ID: {}", id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.warn("Notificación no encontrada para eliminar ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtener notificaciones por usuario
     */
    @GetMapping("/usuario/{usuarioId}")
    @Operation(
            summary = "Notificaciones por usuario",
            description = "Obtiene todas las notificaciones de un usuario específico"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Lista de notificaciones del usuario",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = NotificacionDTO.class)
            )
    )
    public ResponseEntity<List<NotificacionDTO>> getNotificacionesByUsuario(
            @Parameter(description = "ID del usuario", required = true, example = "1")
            @PathVariable Long usuarioId
    ) {
        log.debug("GET /api/v1/notificaciones/usuario/{} - Notificaciones del usuario", usuarioId);

        List<NotificacionDTO> notificaciones = notificacionService.getNotificacionesByUsuario(usuarioId);
        log.debug("Se encontraron {} notificaciones para el usuario {}", notificaciones.size(), usuarioId);
        return ResponseEntity.ok(notificaciones);
    }

    /**
     * Obtener notificaciones por tipo
     */
    @GetMapping("/tipo/{tipo}")
    @Operation(
            summary = "Notificaciones por tipo",
            description = "Obtiene todas las notificaciones de un tipo específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de notificaciones del tipo especificado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = NotificacionDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Tipo inválido"
            )
    })
    public ResponseEntity<List<NotificacionDTO>> getNotificacionesByTipo(
            @Parameter(description = "Tipo de notificación", required = true, example = "RESERVA_CONFIRMADA")
            @PathVariable String tipo
    ) {
        log.debug("GET /api/v1/notificaciones/tipo/{} - Notificaciones por tipo", tipo);

        try {
            List<NotificacionDTO> notificaciones = notificacionService.getNotificacionesByTipo(tipo);
            log.debug("Se encontraron {} notificaciones del tipo {}", notificaciones.size(), tipo);
            return ResponseEntity.ok(notificaciones);
        } catch (IllegalArgumentException e) {
            log.warn("Tipo de notificación inválido: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Obtener notificaciones no leídas por usuario
     */
    @GetMapping("/usuario/{usuarioId}/no-leidas")
    @Operation(
            summary = "Notificaciones no leídas por usuario",
            description = "Obtiene las notificaciones no leídas de un usuario específico"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Lista de notificaciones no leídas del usuario",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = NotificacionDTO.class)
            )
    )
    public ResponseEntity<List<NotificacionDTO>> getNotificacionesNoLeidasByUsuario(
            @Parameter(description = "ID del usuario", required = true, example = "1")
            @PathVariable Long usuarioId
    ) {
        log.debug("GET /api/v1/notificaciones/usuario/{}/no-leidas - Notificaciones no leídas", usuarioId);

        List<NotificacionDTO> notificaciones = notificacionService.getNotificacionesNoLeidasByUsuario(usuarioId);
        log.debug("Se encontraron {} notificaciones no leídas para el usuario {}", notificaciones.size(), usuarioId);
        return ResponseEntity.ok(notificaciones);
    }

    /**
     * Marcar notificación como leída
     */
    @PutMapping("/{id}/marcar-leida")
    @Operation(
            summary = "Marcar notificación como leída",
            description = "Marca una notificación específica como leída"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Notificación marcada como leída exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = NotificacionDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Notificación no encontrada"
            )
    })
    public ResponseEntity<NotificacionDTO> marcarComoLeida(
            @Parameter(description = "ID de la notificación", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.info("PUT /api/v1/notificaciones/{}/marcar-leida - Marcando como leída", id);

        try {
            NotificacionDTO notificacion = notificacionService.marcarComoLeida(id);
            log.info("Notificación marcada como leída ID: {}", id);
            return ResponseEntity.ok(notificacion);
        } catch (RuntimeException e) {
            log.warn("Notificación no encontrada para marcar como leída ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Enviar notificación a usuario
     */
    @PostMapping("/enviar")
    @Operation(
            summary = "Enviar notificación",
            description = "Envía una nueva notificación a un usuario específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Notificación enviada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = NotificacionDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos"
            )
    })
    public ResponseEntity<NotificacionDTO> enviarNotificacion(
            @Parameter(description = "ID del usuario destinatario", required = true, example = "1")
            @RequestParam Long usuarioId,
            @Parameter(description = "Tipo de notificación", required = true, example = "RESERVA_CONFIRMADA")
            @RequestParam String tipo,
            @Parameter(description = "Título de la notificación", required = true, example = "Reserva Confirmada")
            @RequestParam String titulo,
            @Parameter(description = "Mensaje de la notificación", required = true, example = "Su reserva ha sido confirmada")
            @RequestParam String mensaje,
            @Parameter(description = "Canal de envío", required = true, example = "EMAIL")
            @RequestParam String canalEnvio
    ) {
        log.info("POST /api/v1/notificaciones/enviar - Enviando notificación a usuario {}", usuarioId);

        try {
            NotificacionDTO notificacion = notificacionService.enviarNotificacion(usuarioId, tipo, titulo, mensaje, canalEnvio);
            log.info("Notificación enviada exitosamente con ID: {}", notificacion.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(notificacion);
        } catch (IllegalArgumentException e) {
            log.warn("Error de validación al enviar notificación: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Obtener conteo de notificaciones no leídas por usuario
     */
    @GetMapping("/usuario/{usuarioId}/no-leidas/count")
    @Operation(
            summary = "Conteo de notificaciones no leídas",
            description = "Obtiene el número de notificaciones no leídas de un usuario"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Número de notificaciones no leídas",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = Long.class)
            )
    )
    public ResponseEntity<Long> getNotificacionesNoLeidasCountByUsuario(
            @Parameter(description = "ID del usuario", required = true, example = "1")
            @PathVariable Long usuarioId
    ) {
        log.debug("GET /api/v1/notificaciones/usuario/{}/no-leidas/count - Conteo no leídas", usuarioId);

        long count = notificacionService.getNotificacionesNoLeidasCountByUsuario(usuarioId);
        log.debug("Usuario {} tiene {} notificaciones no leídas", usuarioId, count);
        return ResponseEntity.ok(count);
    }

    /**
     * Obtener notificaciones recientes por usuario
     */
    @GetMapping("/usuario/{usuarioId}/recientes")
    @Operation(
            summary = "Notificaciones recientes por usuario",
            description = "Obtiene las notificaciones más recientes de un usuario"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de notificaciones recientes",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = NotificacionDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Parámetro de límite inválido"
            )
    })
    public ResponseEntity<List<NotificacionDTO>> getNotificacionesRecientesByUsuario(
            @Parameter(description = "ID del usuario", required = true, example = "1")
            @PathVariable Long usuarioId,
            @Parameter(description = "Número máximo de notificaciones a obtener", example = "10")
            @RequestParam(defaultValue = "10") int limit
    ) {
        log.debug("GET /api/v1/notificaciones/usuario/{}/recientes?limit={} - Notificaciones recientes", usuarioId, limit);

        try {
            List<NotificacionDTO> notificaciones = notificacionService.getNotificacionesRecientesByUsuario(usuarioId, limit);
            log.debug("Se encontraron {} notificaciones recientes para el usuario {}", notificaciones.size(), usuarioId);
            return ResponseEntity.ok(notificaciones);
        } catch (IllegalArgumentException e) {
            log.warn("Parámetro de límite inválido: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Eliminar notificaciones antiguas
     */
    @DeleteMapping("/limpiar-antiguas")
    @Operation(
            summary = "Eliminar notificaciones antiguas",
            description = "Elimina las notificaciones anteriores a un número de días especificado"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Notificaciones antiguas eliminadas exitosamente"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Parámetro de días inválido"
            )
    })
    public ResponseEntity<String> eliminarNotificacionesAntiguas(
            @Parameter(description = "Número de días de antigüedad", example = "30")
            @RequestParam(defaultValue = "30") int diasAntiguedad
    ) {
        log.info("DELETE /api/v1/notificaciones/limpiar-antiguas - Eliminando notificaciones con más de {} días", diasAntiguedad);

        try {
            notificacionService.eliminarNotificacionesAntiguas(diasAntiguedad);
            log.info("Notificaciones antiguas eliminadas exitosamente");
            return ResponseEntity.ok("Notificaciones antiguas eliminadas exitosamente");
        } catch (IllegalArgumentException e) {
            log.warn("Parámetro de días inválido: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
}
