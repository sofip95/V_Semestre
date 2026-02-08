package org.coworking.presentation;

import org.coworking.domain.dto.SuscripcionDTO;
import org.coworking.domain.service.SuscripcionService;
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

import java.math.BigDecimal;
import java.util.List;

/**
 * Controlador REST para operaciones de suscripciones
 */
@RestController
@RequestMapping("/api/v1/suscripciones")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Suscripciones", description = "Operaciones CRUD para gestión de suscripciones")
@CrossOrigin(origins = "*")
public class SuscripcionController {

    private final SuscripcionService suscripcionService;

    /**
     * Crear una nueva suscripción
     */
    @PostMapping
    @Operation(
            summary = "Crear nueva suscripción",
            description = "Crea una nueva suscripción en el sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Suscripción creada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SuscripcionDTO.class)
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
    public ResponseEntity<SuscripcionDTO> createSuscripcion(
            @Parameter(description = "Datos de la suscripción a crear", required = true)
            @RequestBody SuscripcionDTO suscripcionDTO
    ) {
        log.info("POST /api/v1/suscripciones - Creando suscripción para usuario: {}", suscripcionDTO.getUsuarioId());

        try {
            SuscripcionDTO createdSuscripcion = suscripcionService.createSuscripcion(suscripcionDTO);
            log.info("Suscripción creada exitosamente con ID: {}", createdSuscripcion.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(createdSuscripcion);
        } catch (IllegalArgumentException e) {
            log.warn("Error de validación al crear suscripción: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Obtener suscripción por ID
     */
    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar suscripción por ID",
            description = "Obtiene la información completa de una suscripción"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Suscripción encontrada",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SuscripcionDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Suscripción no encontrada"
            )
    })
    public ResponseEntity<SuscripcionDTO> getSuscripcionById(
            @Parameter(description = "ID de la suscripción", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.debug("GET /api/v1/suscripciones/{} - Buscando suscripción", id);

        try {
            SuscripcionDTO suscripcion = suscripcionService.getSuscripcionById(id);
            return ResponseEntity.ok(suscripcion);
        } catch (RuntimeException e) {
            log.warn("Suscripción no encontrada con ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtener todas las suscripciones
     */
    @GetMapping
    @Operation(
            summary = "Listar todas las suscripciones",
            description = "Obtiene la lista completa de suscripciones"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Lista de suscripciones obtenida exitosamente",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = SuscripcionDTO.class)
            )
    )
    public ResponseEntity<List<SuscripcionDTO>> getAllSuscripciones() {
        log.debug("GET /api/v1/suscripciones - Obteniendo todas las suscripciones");

        List<SuscripcionDTO> suscripciones = suscripcionService.getAllSuscripciones();
        log.debug("Se encontraron {} suscripciones", suscripciones.size());
        return ResponseEntity.ok(suscripciones);
    }

    /**
     * Actualizar suscripción existente
     */
    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar suscripción",
            description = "Actualiza la información de una suscripción existente"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Suscripción actualizada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SuscripcionDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Suscripción no encontrada"
            )
    })
    public ResponseEntity<SuscripcionDTO> updateSuscripcion(
            @Parameter(description = "ID de la suscripción a actualizar", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Datos a actualizar de la suscripción", required = true)
            @RequestBody SuscripcionDTO suscripcionDTO
    ) {
        log.info("PUT /api/v1/suscripciones/{} - Actualizando suscripción", id);

        try {
            SuscripcionDTO updatedSuscripcion = suscripcionService.updateSuscripcion(id, suscripcionDTO);
            log.info("Suscripción actualizada exitosamente ID: {}", id);
            return ResponseEntity.ok(updatedSuscripcion);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("no encontrada")) {
                log.warn("Suscripción no encontrada para actualizar ID: {}", id);
                return ResponseEntity.notFound().build();
            }
            log.warn("Error al actualizar suscripción ID {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Eliminar suscripción
     */
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar suscripción",
            description = "Elimina una suscripción del sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Suscripción eliminada exitosamente"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Suscripción no encontrada"
            )
    })
    public ResponseEntity<Void> deleteSuscripcion(
            @Parameter(description = "ID de la suscripción a eliminar", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.info("DELETE /api/v1/suscripciones/{} - Eliminando suscripción", id);

        try {
            suscripcionService.deleteSuscripcion(id);
            log.info("Suscripción eliminada exitosamente ID: {}", id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.warn("Suscripción no encontrada para eliminar ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtener suscripciones por usuario
     */
    @GetMapping("/usuario/{usuarioId}")
    @Operation(
            summary = "Suscripciones por usuario",
            description = "Obtiene todas las suscripciones de un usuario específico"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Lista de suscripciones del usuario",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = SuscripcionDTO.class)
            )
    )
    public ResponseEntity<List<SuscripcionDTO>> getSuscripcionesByUsuario(
            @Parameter(description = "ID del usuario", required = true, example = "1")
            @PathVariable Long usuarioId
    ) {
        log.debug("GET /api/v1/suscripciones/usuario/{} - Suscripciones del usuario", usuarioId);

        List<SuscripcionDTO> suscripciones = suscripcionService.getSuscripcionesByUsuario(usuarioId);
        log.debug("Se encontraron {} suscripciones para el usuario {}", suscripciones.size(), usuarioId);
        return ResponseEntity.ok(suscripciones);
    }

    /**
     * Obtener suscripciones por tipo
     */
    @GetMapping("/tipo/{tipo}")
    @Operation(
            summary = "Suscripciones por tipo",
            description = "Obtiene todas las suscripciones de un tipo específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de suscripciones del tipo especificado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SuscripcionDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Tipo inválido"
            )
    })
    public ResponseEntity<List<SuscripcionDTO>> getSuscripcionesByTipo(
            @Parameter(description = "Tipo de suscripción", required = true, example = "BASICA")
            @PathVariable String tipo
    ) {
        log.debug("GET /api/v1/suscripciones/tipo/{} - Suscripciones por tipo", tipo);

        try {
            List<SuscripcionDTO> suscripciones = suscripcionService.getSuscripcionesByTipo(tipo);
            log.debug("Se encontraron {} suscripciones del tipo {}", suscripciones.size(), tipo);
            return ResponseEntity.ok(suscripciones);
        } catch (IllegalArgumentException e) {
            log.warn("Tipo de suscripción inválido: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Obtener suscripciones por estado
     */
    @GetMapping("/estado/{estado}")
    @Operation(
            summary = "Suscripciones por estado",
            description = "Obtiene todas las suscripciones de un estado específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de suscripciones del estado especificado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SuscripcionDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Estado inválido"
            )
    })
    public ResponseEntity<List<SuscripcionDTO>> getSuscripcionesByEstado(
            @Parameter(description = "Estado de suscripción", required = true, example = "ACTIVA")
            @PathVariable String estado
    ) {
        log.debug("GET /api/v1/suscripciones/estado/{} - Suscripciones por estado", estado);

        try {
            List<SuscripcionDTO> suscripciones = suscripcionService.getSuscripcionesByEstado(estado);
            log.debug("Se encontraron {} suscripciones en estado {}", suscripciones.size(), estado);
            return ResponseEntity.ok(suscripciones);
        } catch (IllegalArgumentException e) {
            log.warn("Estado de suscripción inválido: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Obtener suscripciones activas por usuario
     */
    @GetMapping("/usuario/{usuarioId}/activas")
    @Operation(
            summary = "Suscripciones activas por usuario",
            description = "Obtiene las suscripciones activas de un usuario específico"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Lista de suscripciones activas del usuario",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = SuscripcionDTO.class)
            )
    )
    public ResponseEntity<List<SuscripcionDTO>> getSuscripcionesActivasByUsuario(
            @Parameter(description = "ID del usuario", required = true, example = "1")
            @PathVariable Long usuarioId
    ) {
        log.debug("GET /api/v1/suscripciones/usuario/{}/activas - Suscripciones activas", usuarioId);

        List<SuscripcionDTO> suscripciones = suscripcionService.getSuscripcionesActivasByUsuario(usuarioId);
        log.debug("Se encontraron {} suscripciones activas para el usuario {}", suscripciones.size(), usuarioId);
        return ResponseEntity.ok(suscripciones);
    }

    /**
     * Cancelar suscripción
     */
    @PutMapping("/{id}/cancelar")
    @Operation(
            summary = "Cancelar suscripción",
            description = "Cancela una suscripción específica"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Suscripción cancelada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SuscripcionDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Suscripción no encontrada"
            )
    })
    public ResponseEntity<SuscripcionDTO> cancelarSuscripcion(
            @Parameter(description = "ID de la suscripción", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.info("PUT /api/v1/suscripciones/{}/cancelar - Cancelando suscripción", id);

        try {
            SuscripcionDTO suscripcion = suscripcionService.cancelarSuscripcion(id);
            log.info("Suscripción cancelada exitosamente ID: {}", id);
            return ResponseEntity.ok(suscripcion);
        } catch (RuntimeException e) {
            log.warn("Suscripción no encontrada para cancelar ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Suspender suscripción
     */
    @PutMapping("/{id}/suspender")
    @Operation(
            summary = "Suspender suscripción",
            description = "Suspende una suscripción específica"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Suscripción suspendida exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SuscripcionDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Suscripción no encontrada"
            )
    })
    public ResponseEntity<SuscripcionDTO> suspenderSuscripcion(
            @Parameter(description = "ID de la suscripción", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.info("PUT /api/v1/suscripciones/{}/suspender - Suspendiendo suscripción", id);

        try {
            SuscripcionDTO suscripcion = suscripcionService.suspenderSuscripcion(id);
            log.info("Suscripción suspendida exitosamente ID: {}", id);
            return ResponseEntity.ok(suscripcion);
        } catch (RuntimeException e) {
            log.warn("Suscripción no encontrada para suspender ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Reactivar suscripción
     */
    @PutMapping("/{id}/reactivar")
    @Operation(
            summary = "Reactivar suscripción",
            description = "Reactiva una suscripción específica"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Suscripción reactivada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SuscripcionDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Suscripción no encontrada"
            )
    })
    public ResponseEntity<SuscripcionDTO> reactivarSuscripcion(
            @Parameter(description = "ID de la suscripción", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.info("PUT /api/v1/suscripciones/{}/reactivar - Reactivando suscripción", id);

        try {
            SuscripcionDTO suscripcion = suscripcionService.reactivarSuscripcion(id);
            log.info("Suscripción reactivada exitosamente ID: {}", id);
            return ResponseEntity.ok(suscripcion);
        } catch (RuntimeException e) {
            log.warn("Suscripción no encontrada para reactivar ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Renovar suscripción
     */
    @PutMapping("/{id}/renovar")
    @Operation(
            summary = "Renovar suscripción",
            description = "Renueva una suscripción específica extendiendo su fecha de fin"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Suscripción renovada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SuscripcionDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "La suscripción no puede ser renovada"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Suscripción no encontrada"
            )
    })
    public ResponseEntity<SuscripcionDTO> renovarSuscripcion(
            @Parameter(description = "ID de la suscripción", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.info("PUT /api/v1/suscripciones/{}/renovar - Renovando suscripción", id);

        try {
            SuscripcionDTO suscripcion = suscripcionService.renovarSuscripcion(id);
            log.info("Suscripción renovada exitosamente ID: {}", id);
            return ResponseEntity.ok(suscripcion);
        } catch (IllegalStateException e) {
            log.warn("No se puede renovar la suscripción ID {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            log.warn("Suscripción no encontrada para renovar ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Cambiar tipo de suscripción
     */
    @PutMapping("/{id}/cambiar-tipo")
    @Operation(
            summary = "Cambiar tipo de suscripción",
            description = "Cambia el tipo y precio de una suscripción específica"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Tipo de suscripción cambiado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SuscripcionDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Suscripción no encontrada"
            )
    })
    public ResponseEntity<SuscripcionDTO> cambiarTipoSuscripcion(
            @Parameter(description = "ID de la suscripción", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Nuevo tipo de suscripción", required = true, example = "PREMIUM")
            @RequestParam String nuevoTipo,
            @Parameter(description = "Nuevo precio mensual", required = true, example = "29.99")
            @RequestParam BigDecimal nuevoPrecio
    ) {
        log.info("PUT /api/v1/suscripciones/{}/cambiar-tipo - Cambiando tipo a: {}", id, nuevoTipo);

        try {
            SuscripcionDTO suscripcion = suscripcionService.cambiarTipoSuscripcion(id, nuevoTipo, nuevoPrecio);
            log.info("Tipo de suscripción cambiado exitosamente ID: {}", id);
            return ResponseEntity.ok(suscripcion);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("no encontrada")) {
                log.warn("Suscripción no encontrada para cambiar tipo ID: {}", id);
                return ResponseEntity.notFound().build();
            }
            log.warn("Error al cambiar tipo de suscripción ID {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Verificar si usuario tiene suscripción activa
     */
    @GetMapping("/usuario/{usuarioId}/tiene-activa")
    @Operation(
            summary = "Verificar suscripción activa",
            description = "Verifica si un usuario tiene una suscripción activa"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Resultado de la verificación",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = Boolean.class)
            )
    )
    public ResponseEntity<Boolean> tieneSuscripcionActiva(
            @Parameter(description = "ID del usuario", required = true, example = "1")
            @PathVariable Long usuarioId
    ) {
        log.debug("GET /api/v1/suscripciones/usuario/{}/tiene-activa - Verificando suscripción activa", usuarioId);

        boolean tieneActiva = suscripcionService.tieneSuscripcionActiva(usuarioId);
        log.debug("Usuario {} tiene suscripción activa: {}", usuarioId, tieneActiva);
        return ResponseEntity.ok(tieneActiva);
    }

    /**
     * Obtener suscripción activa de usuario
     */
    @GetMapping("/usuario/{usuarioId}/activa")
    @Operation(
            summary = "Obtener suscripción activa",
            description = "Obtiene la suscripción activa de un usuario específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Suscripción activa encontrada",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SuscripcionDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No se encontró suscripción activa"
            )
    })
    public ResponseEntity<SuscripcionDTO> getSuscripcionActivaByUsuario(
            @Parameter(description = "ID del usuario", required = true, example = "1")
            @PathVariable Long usuarioId
    ) {
        log.debug("GET /api/v1/suscripciones/usuario/{}/activa - Obteniendo suscripción activa", usuarioId);

        try {
            SuscripcionDTO suscripcion = suscripcionService.getSuscripcionActivaByUsuario(usuarioId);
            return ResponseEntity.ok(suscripcion);
        } catch (RuntimeException e) {
            log.warn("No se encontró suscripción activa para usuario {}", usuarioId);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Calcular costo de renovación
     */
    @GetMapping("/{id}/costo-renovacion")
    @Operation(
            summary = "Calcular costo de renovación",
            description = "Calcula el costo de renovar una suscripción específica"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Costo calculado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = BigDecimal.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Suscripción no encontrada"
            )
    })
    public ResponseEntity<BigDecimal> calcularCostoRenovacion(
            @Parameter(description = "ID de la suscripción", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.debug("GET /api/v1/suscripciones/{}/costo-renovacion - Calculando costo de renovación", id);

        try {
            BigDecimal costo = suscripcionService.calcularCostoRenovacion(id);
            return ResponseEntity.ok(costo);
        } catch (RuntimeException e) {
            log.warn("Suscripción no encontrada para calcular costo ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtener suscripciones próximas a vencer
     */
    @GetMapping("/proximas-vencer")
    @Operation(
            summary = "Suscripciones próximas a vencer",
            description = "Obtiene las suscripciones que vencerán en un número específico de días"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de suscripciones próximas a vencer",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SuscripcionDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Parámetro de días inválido"
            )
    })
    public ResponseEntity<List<SuscripcionDTO>> getSuscripcionesProximasAVencer(
            @Parameter(description = "Número de días", example = "7")
            @RequestParam(defaultValue = "7") int dias
    ) {
        log.debug("GET /api/v1/suscripciones/proximas-vencer - Suscripciones próximas a vencer en {} días", dias);

        try {
            List<SuscripcionDTO> suscripciones = suscripcionService.getSuscripcionesProximasAVencer(dias);
            log.debug("Se encontraron {} suscripciones próximas a vencer", suscripciones.size());
            return ResponseEntity.ok(suscripciones);
        } catch (IllegalArgumentException e) {
            log.warn("Parámetro de días inválido: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Obtener estadísticas de suscripciones
     */
    @GetMapping("/estadisticas")
    @Operation(
            summary = "Estadísticas de suscripciones",
            description = "Obtiene estadísticas generales de las suscripciones"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Estadísticas obtenidas exitosamente"
    )
    public ResponseEntity<String> getEstadisticas() {
        log.debug("GET /api/v1/suscripciones/estadisticas - Obteniendo estadísticas");

        long total = suscripcionService.getTotalSuscripciones();
        long activas = suscripcionService.getTotalSuscripcionesActivas();
        BigDecimal ingresos = suscripcionService.getIngresosMensuales();

        String estadisticas = String.format(
            "{\"totalSuscripciones\": %d, \"suscripcionesActivas\": %d, \"ingresosMensuales\": %.2f}",
            total, activas, ingresos
        );

        log.debug("Estadísticas: {}", estadisticas);
        return ResponseEntity.ok(estadisticas);
    }
}
