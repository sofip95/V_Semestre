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
import org.coworking.domain.dto.PagoDTO;
import org.coworking.domain.service.PagoService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controlador REST para operaciones de pagos
 */
@RestController
@RequestMapping("/api/v1/pagos")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Pagos", description = "Operaciones CRUD para gestión de pagos")
@CrossOrigin(origins = "*")
public class PagoController {

    private final PagoService pagoService;

    /**
     * Crear un nuevo pago
     */
    @PostMapping
    @Operation(
            summary = "Crear nuevo pago",
            description = "Crea un nuevo pago verificando los datos proporcionados"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Pago creado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PagoDTO.class)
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
    public ResponseEntity<PagoDTO> createPago(
            @Parameter(description = "Datos del pago a crear", required = true)
            @RequestBody PagoDTO pagoDTO
    ) {
        log.info("POST /api/v1/pagos - Creando pago para usuario {} por monto {}",
                pagoDTO.getUsuarioId(), pagoDTO.getMonto());

        try {
            PagoDTO createdPago = pagoService.createPago(pagoDTO);
            log.info("Pago creado exitosamente con ID: {}", createdPago.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(createdPago);
        } catch (IllegalArgumentException e) {
            log.warn("Error de validación al crear pago: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Obtener pago por ID
     */
    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar pago por ID",
            description = "Obtiene la información completa de un pago"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Pago encontrado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PagoDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Pago no encontrado"
            )
    })
    public ResponseEntity<PagoDTO> getPagoById(
            @Parameter(description = "ID del pago", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.debug("GET /api/v1/pagos/{} - Buscando pago", id);

        try {
            PagoDTO pago = pagoService.getPagoById(id);
            return ResponseEntity.ok(pago);
        } catch (RuntimeException e) {
            log.warn("Pago no encontrado con ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtener todos los pagos
     */
    @GetMapping
    @Operation(
            summary = "Listar todos los pagos",
            description = "Obtiene la lista completa de pagos"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de pagos obtenida exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PagoDTO.class)
                    )
            )
    })
    public ResponseEntity<List<PagoDTO>> getAllPagos() {
        log.debug("GET /api/v1/pagos - Obteniendo todos los pagos");

        List<PagoDTO> pagos = pagoService.getAllPagos();
        log.debug("Se encontraron {} pagos", pagos.size());
        return ResponseEntity.ok(pagos);
    }

    /**
     * Actualizar pago existente
     */
    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar pago",
            description = "Actualiza la información de un pago existente"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Pago actualizado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PagoDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Pago no encontrado"
            )
    })
    public ResponseEntity<PagoDTO> updatePago(
            @Parameter(description = "ID del pago a actualizar", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Datos a actualizar del pago", required = true)
            @RequestBody PagoDTO pagoDTO
    ) {
        log.info("PUT /api/v1/pagos/{} - Actualizando pago", id);

        try {
            PagoDTO updatedPago = pagoService.updatePago(id, pagoDTO);
            log.info("Pago actualizado exitosamente ID: {}", id);
            return ResponseEntity.ok(updatedPago);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("no encontrado")) {
                log.warn("Pago no encontrado para actualizar ID: {}", id);
                return ResponseEntity.notFound().build();
            }
            log.warn("Error al actualizar pago ID {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Eliminar pago
     */
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar pago",
            description = "Elimina un pago del sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Pago eliminado exitosamente"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Pago no encontrado"
            )
    })
    public ResponseEntity<Void> deletePago(
            @Parameter(description = "ID del pago a eliminar", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.info("DELETE /api/v1/pagos/{} - Eliminando pago", id);

        try {
            pagoService.deletePago(id);
            log.info("Pago eliminado exitosamente ID: {}", id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.warn("Pago no encontrado para eliminar ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Buscar pagos por usuario
     */
    @GetMapping("/usuario/{usuarioId}")
    @Operation(
            summary = "Pagos por usuario",
            description = "Obtiene todos los pagos de un usuario específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de pagos del usuario",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PagoDTO.class)
                    )
            )
    })
    public ResponseEntity<List<PagoDTO>> getPagosByUsuario(
            @Parameter(description = "ID del usuario", required = true, example = "1")
            @PathVariable Long usuarioId
    ) {
        log.debug("GET /api/v1/pagos/usuario/{} - Pagos por usuario", usuarioId);

        List<PagoDTO> pagos = pagoService.getPagosByUsuario(usuarioId);
        log.debug("Se encontraron {} pagos del usuario {}", pagos.size(), usuarioId);
        return ResponseEntity.ok(pagos);
    }

    /**
     * Buscar pagos por reserva
     */
    @GetMapping("/reserva/{reservaId}")
    @Operation(
            summary = "Pagos por reserva",
            description = "Obtiene todos los pagos de una reserva específica"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de pagos de la reserva",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PagoDTO.class)
                    )
            )
    })
    public ResponseEntity<List<PagoDTO>> getPagosByReserva(
            @Parameter(description = "ID de la reserva", required = true, example = "1")
            @PathVariable Long reservaId
    ) {
        log.debug("GET /api/v1/pagos/reserva/{} - Pagos por reserva", reservaId);

        List<PagoDTO> pagos = pagoService.getPagosByReserva(reservaId);
        log.debug("Se encontraron {} pagos de la reserva {}", pagos.size(), reservaId);
        return ResponseEntity.ok(pagos);
    }

    /**
     * Buscar pagos por estado
     */
    @GetMapping("/estado/{estado}")
    @Operation(
            summary = "Pagos por estado",
            description = "Obtiene todos los pagos con un estado específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de pagos por estado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PagoDTO.class)
                    )
            )
    })
    public ResponseEntity<List<PagoDTO>> getPagosByEstado(
            @Parameter(description = "Estado del pago", required = true, example = "COMPLETADO")
            @PathVariable String estado
    ) {
        log.debug("GET /api/v1/pagos/estado/{} - Pagos por estado", estado);

        List<PagoDTO> pagos = pagoService.getPagosByEstado(estado);
        log.debug("Se encontraron {} pagos con estado {}", pagos.size(), estado);
        return ResponseEntity.ok(pagos);
    }

    /**
     * Buscar pagos por método de pago
     */
    @GetMapping("/metodo/{metodoPago}")
    @Operation(
            summary = "Pagos por método de pago",
            description = "Obtiene todos los pagos con un método de pago específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de pagos por método de pago",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PagoDTO.class)
                    )
            )
    })
    public ResponseEntity<List<PagoDTO>> getPagosByMetodoPago(
            @Parameter(description = "Método de pago", required = true, example = "TARJETA_CREDITO")
            @PathVariable String metodoPago
    ) {
        log.debug("GET /api/v1/pagos/metodo/{} - Pagos por método de pago", metodoPago);

        List<PagoDTO> pagos = pagoService.getPagosByMetodoPago(metodoPago);
        log.debug("Se encontraron {} pagos con método {}", pagos.size(), metodoPago);
        return ResponseEntity.ok(pagos);
    }

    /**
     * Buscar pagos por rango de fechas
     */
    @GetMapping("/fecha")
    @Operation(
            summary = "Pagos por rango de fechas",
            description = "Obtiene todos los pagos en un rango de fechas"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de pagos en el rango de fechas",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PagoDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Parámetros de fecha inválidos"
            )
    })
    public ResponseEntity<List<PagoDTO>> getPagosByFechaRange(
            @Parameter(description = "Fecha de inicio", required = true, example = "2025-01-01T00:00:00")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @Parameter(description = "Fecha de fin", required = true, example = "2025-01-31T23:59:59")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end
    ) {
        log.debug("GET /api/v1/pagos/fecha - Pagos entre {} y {}", start, end);

        try {
            List<PagoDTO> pagos = pagoService.getPagosByFechaRange(start, end);
            log.debug("Se encontraron {} pagos en el rango de fechas", pagos.size());
            return ResponseEntity.ok(pagos);
        } catch (Exception e) {
            log.warn("Error al buscar pagos por rango de fechas: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Buscar pagos por monto mayor a
     */
    @GetMapping("/monto-mayor/{monto}")
    @Operation(
            summary = "Pagos por monto mayor a",
            description = "Obtiene todos los pagos con monto mayor al especificado"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de pagos con monto mayor",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PagoDTO.class)
                    )
            )
    })
    public ResponseEntity<List<PagoDTO>> getPagosByMontoGreaterThan(
            @Parameter(description = "Monto mínimo", required = true, example = "1000.00")
            @PathVariable BigDecimal monto
    ) {
        log.debug("GET /api/v1/pagos/monto-mayor/{} - Pagos con monto mayor a", monto);

        List<PagoDTO> pagos = pagoService.getPagosByMontoGreaterThan(monto);
        log.debug("Se encontraron {} pagos con monto mayor a {}", pagos.size(), monto);
        return ResponseEntity.ok(pagos);
    }

    /**
     * Buscar pagos por referencia externa
     */
    @GetMapping("/referencia/{referenciaExterna}")
    @Operation(
            summary = "Pagos por referencia externa",
            description = "Obtiene el pago con una referencia externa específica"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de pagos con la referencia externa",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PagoDTO.class)
                    )
            )
    })
    public ResponseEntity<List<PagoDTO>> getPagosByReferenciaExterna(
            @Parameter(description = "Referencia externa del pago", required = true, example = "TXN-123456789")
            @PathVariable String referenciaExterna
    ) {
        log.debug("GET /api/v1/pagos/referencia/{} - Pagos por referencia externa", referenciaExterna);

        List<PagoDTO> pagos = pagoService.getPagosByReferenciaExterna(referenciaExterna);
        log.debug("Se encontraron {} pagos con referencia externa {}", pagos.size(), referenciaExterna);
        return ResponseEntity.ok(pagos);
    }

    /**
     * Obtener pagos pendientes
     */
    @GetMapping("/pendientes")
    @Operation(
            summary = "Pagos pendientes",
            description = "Obtiene todos los pagos pendientes de procesamiento"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Lista de pagos pendientes",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = PagoDTO.class)
            )
    )
    public ResponseEntity<List<PagoDTO>> getPagosPendientes() {
        log.debug("GET /api/v1/pagos/pendientes - Pagos pendientes");

        List<PagoDTO> pagosPendientes = pagoService.getPagosPendientes();
        log.debug("Se encontraron {} pagos pendientes", pagosPendientes.size());
        return ResponseEntity.ok(pagosPendientes);
    }

    /**
     * Procesar pago
     */
    @PutMapping("/{id}/procesar")
    @Operation(
            summary = "Procesar pago",
            description = "Procesa un pago pendiente (simula procesamiento de pago)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Pago procesado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PagoDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "No se puede procesar el pago"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Pago no encontrado"
            )
    })
    public ResponseEntity<PagoDTO> procesarPago(
            @Parameter(description = "ID del pago a procesar", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.info("PUT /api/v1/pagos/{}/procesar - Procesando pago", id);

        try {
            PagoDTO processedPago = pagoService.procesarPago(id);
            log.info("Pago procesado exitosamente ID: {}", id);
            return ResponseEntity.ok(processedPago);
        } catch (IllegalArgumentException e) {
            log.warn("No se puede procesar el pago ID {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            log.warn("Pago no encontrado para procesar ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Cancelar pago
     */
    @PutMapping("/{id}/cancelar")
    @Operation(
            summary = "Cancelar pago",
            description = "Cancela un pago pendiente"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Pago cancelado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PagoDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "No se puede cancelar el pago"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Pago no encontrado"
            )
    })
    public ResponseEntity<PagoDTO> cancelarPago(
            @Parameter(description = "ID del pago a cancelar", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.info("PUT /api/v1/pagos/{}/cancelar - Cancelando pago", id);

        try {
            PagoDTO cancelledPago = pagoService.cancelarPago(id);
            log.info("Pago cancelado exitosamente ID: {}", id);
            return ResponseEntity.ok(cancelledPago);
        } catch (IllegalArgumentException e) {
            log.warn("No se puede cancelar el pago ID {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            log.warn("Pago no encontrado para cancelar ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Reembolsar pago
     */
    @PutMapping("/{id}/reembolsar")
    @Operation(
            summary = "Reembolsar pago",
            description = "Reembolsa un pago completado"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Pago reembolsado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PagoDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "No se puede reembolsar el pago"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Pago no encontrado"
            )
    })
    public ResponseEntity<PagoDTO> reembolsarPago(
            @Parameter(description = "ID del pago a reembolsar", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.info("PUT /api/v1/pagos/{}/reembolsar - Reembolsando pago", id);

        try {
            PagoDTO refundedPago = pagoService.reembolsarPago(id);
            log.info("Pago reembolsado exitosamente ID: {}", id);
            return ResponseEntity.ok(refundedPago);
        } catch (IllegalArgumentException e) {
            log.warn("No se puede reembolsar el pago ID {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            log.warn("Pago no encontrado para reembolsar ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtener estadísticas de pagos
     */
    @GetMapping("/estadisticas")
    @Operation(
            summary = "Estadísticas de pagos",
            description = "Obtiene estadísticas generales de pagos"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Estadísticas de pagos",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = Object.class)
            )
    )
    public ResponseEntity<java.util.Map<String, Long>> getEstadisticasPagos() {
        log.debug("GET /api/v1/pagos/estadisticas - Estadísticas de pagos");

        long totalPagos = pagoService.getTotalPagosCount();
        long pagosCompletados = pagoService.getPagosCountByEstado("COMPLETADO");
        long pagosPendientes = pagoService.getPagosCountByEstado("PENDIENTE");
        long pagosFallidos = pagoService.getPagosCountByEstado("FALLIDO");

        java.util.Map<String, Long> estadisticas = java.util.Map.of(
            "totalPagos", totalPagos,
            "pagosCompletados", pagosCompletados,
            "pagosPendientes", pagosPendientes,
            "pagosFallidos", pagosFallidos
        );

        log.debug("Estadísticas obtenidas: total={}, completados={}, pendientes={}, fallidos={}",
                totalPagos, pagosCompletados, pagosPendientes, pagosFallidos);
        return ResponseEntity.ok(estadisticas);
    }
}
