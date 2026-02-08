package org.coworking.presentation;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.coworking.domain.dto.ReservaDTO;
import org.coworking.domain.service.ReservaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Controlador REST para operaciones de reservas
 */
@RestController
@RequestMapping("/api/v1/reservas")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Reservas", description = "Operaciones CRUD para gestión de reservas")
@CrossOrigin(origins = "*")
public class ReservaController {

    private final ReservaService reservaService;

    /**
     * Crear una nueva reserva
     */
    @PostMapping
    @Operation(
            summary = "Crear nueva reserva",
            description = "Crea una nueva reserva verificando disponibilidad del recurso"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Reserva creada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ReservaDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos o recurso no disponible",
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
    public ResponseEntity<ReservaDTO> createReserva(
            @Parameter(description = "Datos de la reserva a crear", required = true)
            @RequestBody ReservaDTO reservaDTO
    ) {
        log.info("POST /api/v1/reservas - Creando reserva para usuario {} y recurso {}",
                reservaDTO.getUsuarioId(), reservaDTO.getRecursoId());

        try {
            ReservaDTO createdReserva = reservaService.createReserva(reservaDTO);
            log.info("Reserva creada exitosamente con ID: {}", createdReserva.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(createdReserva);
        } catch (IllegalArgumentException e) {
            log.warn("Error de validación al crear reserva: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Obtener reserva por ID
     */
    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar reserva por ID",
            description = "Obtiene la información completa de una reserva"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Reserva encontrada",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ReservaDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Reserva no encontrada"
            )
    })
    public ResponseEntity<ReservaDTO> getReservaById(
            @Parameter(description = "ID de la reserva", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.debug("GET /api/v1/reservas/{} - Buscando reserva", id);

        try {
            ReservaDTO reserva = reservaService.getReservaById(id);
            return ResponseEntity.ok(reserva);
        } catch (RuntimeException e) {
            log.warn("Reserva no encontrada con ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtener todas las reservas
     */
    @GetMapping
    @Operation(
            summary = "Listar todas las reservas",
            description = "Obtiene la lista completa de reservas"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de reservas obtenida exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ReservaDTO.class)
                    )
            )
    })
    public ResponseEntity<List<ReservaDTO>> getAllReservas() {
        log.debug("GET /api/v1/reservas - Obteniendo todas las reservas");

        List<ReservaDTO> reservas = reservaService.getAllReservas();
        log.debug("Se encontraron {} reservas", reservas.size());
        return ResponseEntity.ok(reservas);
    }

    /**
     * Actualizar reserva existente
     */
    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar reserva",
            description = "Actualiza la información de una reserva existente"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Reserva actualizada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ReservaDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Reserva no encontrada"
            )
    })
    public ResponseEntity<ReservaDTO> updateReserva(
            @Parameter(description = "ID de la reserva a actualizar", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Datos a actualizar de la reserva", required = true)
            @RequestBody ReservaDTO reservaDTO
    ) {
        log.info("PUT /api/v1/reservas/{} - Actualizando reserva", id);

        try {
            ReservaDTO updatedReserva = reservaService.updateReserva(id, reservaDTO);
            log.info("Reserva actualizada exitosamente ID: {}", id);
            return ResponseEntity.ok(updatedReserva);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("no encontrada")) {
                log.warn("Reserva no encontrada para actualizar ID: {}", id);
                return ResponseEntity.notFound().build();
            }
            log.warn("Error al actualizar reserva ID {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Eliminar reserva
     */
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar reserva",
            description = "Elimina una reserva del sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Reserva eliminada exitosamente"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Reserva no encontrada"
            )
    })
    public ResponseEntity<Void> deleteReserva(
            @Parameter(description = "ID de la reserva a eliminar", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.info("DELETE /api/v1/reservas/{} - Eliminando reserva", id);

        try {
            reservaService.deleteReserva(id);
            log.info("Reserva eliminada exitosamente ID: {}", id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.warn("Reserva no encontrada para eliminar ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Buscar reservas por usuario
     */
    @GetMapping("/usuario/{usuarioId}")
    @Operation(
            summary = "Reservas por usuario",
            description = "Obtiene todas las reservas de un usuario específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de reservas del usuario",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ReservaDTO.class)
                    )
            )
    })
    public ResponseEntity<List<ReservaDTO>> getReservasByUsuario(
            @Parameter(description = "ID del usuario", required = true, example = "1")
            @PathVariable Long usuarioId
    ) {
        log.debug("GET /api/v1/reservas/usuario/{} - Reservas por usuario", usuarioId);

        List<ReservaDTO> reservas = reservaService.getReservasByUsuario(usuarioId);
        log.debug("Se encontraron {} reservas del usuario {}", reservas.size(), usuarioId);
        return ResponseEntity.ok(reservas);
    }

    /**
     * Buscar reservas por recurso
     */
    @GetMapping("/recurso/{recursoId}")
    @Operation(
            summary = "Reservas por recurso",
            description = "Obtiene todas las reservas de un recurso específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de reservas del recurso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ReservaDTO.class)
                    )
            )
    })
    public ResponseEntity<List<ReservaDTO>> getReservasByRecurso(
            @Parameter(description = "ID del recurso", required = true, example = "1")
            @PathVariable Long recursoId
    ) {
        log.debug("GET /api/v1/reservas/recurso/{} - Reservas por recurso", recursoId);

        List<ReservaDTO> reservas = reservaService.getReservasByRecurso(recursoId);
        log.debug("Se encontraron {} reservas del recurso {}", reservas.size(), recursoId);
        return ResponseEntity.ok(reservas);
    }

    /**
     * Buscar reservas por estado
     */
    @GetMapping("/estado/{estado}")
    @Operation(
            summary = "Reservas por estado",
            description = "Obtiene todas las reservas con un estado específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de reservas por estado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ReservaDTO.class)
                    )
            )
    })
    public ResponseEntity<List<ReservaDTO>> getReservasByEstado(
            @Parameter(description = "Estado de la reserva", required = true, example = "CONFIRMADA")
            @PathVariable String estado
    ) {
        log.debug("GET /api/v1/reservas/estado/{} - Reservas por estado", estado);

        List<ReservaDTO> reservas = reservaService.getReservasByEstado(estado);
        log.debug("Se encontraron {} reservas con estado {}", reservas.size(), estado);
        return ResponseEntity.ok(reservas);
    }

    /**
     * Obtener reservas activas
     */
    @GetMapping("/activas")
    @Operation(
            summary = "Reservas activas",
            description = "Obtiene todas las reservas activas (pendientes o confirmadas)"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Lista de reservas activas",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ReservaDTO.class)
            )
    )
    public ResponseEntity<List<ReservaDTO>> getReservasActivas() {
        log.debug("GET /api/v1/reservas/activas - Reservas activas");

        List<ReservaDTO> reservasActivas = reservaService.getReservasActivas();
        log.debug("Se encontraron {} reservas activas", reservasActivas.size());
        return ResponseEntity.ok(reservasActivas);
    }

    /**
     * Obtener reservas futuras
     */
    @GetMapping("/futuras")
    @Operation(
            summary = "Reservas futuras",
            description = "Obtiene todas las reservas futuras"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Lista de reservas futuras",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ReservaDTO.class)
            )
    )
    public ResponseEntity<List<ReservaDTO>> getReservasFuturas() {
        log.debug("GET /api/v1/reservas/futuras - Reservas futuras");

        List<ReservaDTO> reservasFuturas = reservaService.getReservasFuturas();
        log.debug("Se encontraron {} reservas futuras", reservasFuturas.size());
        return ResponseEntity.ok(reservasFuturas);
    }

    /**
     * Verificar disponibilidad de recurso
     */
    @GetMapping("/disponibilidad")
    @Operation(
            summary = "Verificar disponibilidad",
            description = "Verifica si un recurso está disponible en un horario específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Disponibilidad verificada",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Boolean.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Parámetros inválidos"
            )
    })
    public ResponseEntity<Boolean> checkDisponibilidad(
            @Parameter(description = "ID del recurso", required = true, example = "1")
            @RequestParam Long recursoId,
            @Parameter(description = "Fecha y hora de inicio", required = true, example = "2025-01-15T09:00:00")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @Parameter(description = "Fecha y hora de fin", required = true, example = "2025-01-15T17:00:00")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin
    ) {
        log.debug("GET /api/v1/reservas/disponibilidad - Verificando disponibilidad recurso {} entre {} y {}",
                recursoId, fechaInicio, fechaFin);

        try {
            boolean disponible = reservaService.isRecursoDisponible(recursoId, fechaInicio, fechaFin);
            return ResponseEntity.ok(disponible);
        } catch (Exception e) {
            log.warn("Error al verificar disponibilidad: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Cancelar reserva
     */
    @PutMapping("/{id}/cancelar")
    @Operation(
            summary = "Cancelar reserva",
            description = "Cancela una reserva pendiente o confirmada"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Reserva cancelada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ReservaDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "No se puede cancelar la reserva"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Reserva no encontrada"
            )
    })
    public ResponseEntity<ReservaDTO> cancelarReserva(
            @Parameter(description = "ID de la reserva a cancelar", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.info("PUT /api/v1/reservas/{}/cancelar - Cancelando reserva", id);

        try {
            ReservaDTO cancelledReserva = reservaService.cancelarReserva(id);
            log.info("Reserva cancelada exitosamente ID: {}", id);
            return ResponseEntity.ok(cancelledReserva);
        } catch (IllegalArgumentException e) {
            log.warn("No se puede cancelar la reserva ID {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            log.warn("Reserva no encontrada para cancelar ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Confirmar reserva
     */
    @PutMapping("/{id}/confirmar")
    @Operation(
            summary = "Confirmar reserva",
            description = "Confirma una reserva pendiente"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Reserva confirmada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ReservaDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "No se puede confirmar la reserva"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Reserva no encontrada"
            )
    })
    public ResponseEntity<ReservaDTO> confirmarReserva(
            @Parameter(description = "ID de la reserva a confirmar", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.info("PUT /api/v1/reservas/{}/confirmar - Confirmando reserva", id);

        try {
            ReservaDTO confirmedReserva = reservaService.confirmarReserva(id);
            log.info("Reserva confirmada exitosamente ID: {}", id);
            return ResponseEntity.ok(confirmedReserva);
        } catch (IllegalArgumentException e) {
            log.warn("No se puede confirmar la reserva ID {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            log.warn("Reserva no encontrada para confirmar ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Completar reserva
     */
    @PutMapping("/{id}/completar")
    @Operation(
            summary = "Completar reserva",
            description = "Completa una reserva confirmada"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Reserva completada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ReservaDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "No se puede completar la reserva"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Reserva no encontrada"
            )
    })
    public ResponseEntity<ReservaDTO> completarReserva(
            @Parameter(description = "ID de la reserva a completar", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.info("PUT /api/v1/reservas/{}/completar - Completando reserva", id);

        try {
            ReservaDTO completedReserva = reservaService.completarReserva(id);
            log.info("Reserva completada exitosamente ID: {}", id);
            return ResponseEntity.ok(completedReserva);
        } catch (IllegalArgumentException e) {
            log.warn("No se puede completar la reserva ID {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            log.warn("Reserva no encontrada para completar ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtener total de reservas
     */
    @GetMapping("/count")
    @Operation(
            summary = "Total de reservas",
            description = "Obtiene el número total de reservas en el sistema"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Número total de reservas",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = Long.class)
            )
    )
    public ResponseEntity<Long> getTotalReservasCount() {
        log.debug("GET /api/v1/reservas/count - Total de reservas");

        long total = reservaService.getTotalReservasCount();
        log.debug("Total de reservas: {}", total);
        return ResponseEntity.ok(total);
    }
}
