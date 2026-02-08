package org.coworking.presentation;

import org.coworking.domain.dto.RecursoDTO;
import org.coworking.domain.service.RecursoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controlador REST para operaciones de recursos
 */
@RestController
@RequestMapping("/api/v1/recursos")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Recursos", description = "Operaciones CRUD para gestión de recursos")
@CrossOrigin(origins = "*")
public class RecursoController {

    private final RecursoService recursoService;

    /**
     * Crear un nuevo recurso
     */
    @PostMapping
    @Operation(
            summary = "Crear nuevo recurso",
            description = "Crea un nuevo recurso en el sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Recurso creado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RecursoDTO.class)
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
    public ResponseEntity<RecursoDTO> createRecurso(
            @Parameter(description = "Datos del recurso a crear", required = true)
            @RequestBody RecursoDTO recursoDTO
    ) {
        log.info("POST /api/v1/recursos - Creando recurso: {}", recursoDTO.getNombre());

        try {
            RecursoDTO createdRecurso = recursoService.createRecurso(recursoDTO);
            log.info("Recurso creado exitosamente con ID: {}", createdRecurso.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(createdRecurso);
        } catch (IllegalArgumentException e) {
            log.warn("Error de validación al crear recurso: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Obtener recurso por ID
     */
    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar recurso por ID",
            description = "Obtiene la información completa de un recurso"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Recurso encontrado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RecursoDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Recurso no encontrado"
            )
    })
    public ResponseEntity<RecursoDTO> getRecursoById(
            @Parameter(description = "ID del recurso", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.debug("GET /api/v1/recursos/{} - Buscando recurso", id);

        try {
            RecursoDTO recurso = recursoService.getRecursoById(id);
            return ResponseEntity.ok(recurso);
        } catch (RuntimeException e) {
            log.warn("Recurso no encontrado con ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtener todos los recursos
     */
    @GetMapping
    @Operation(
            summary = "Listar todos los recursos",
            description = "Obtiene la lista completa de recursos"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de recursos obtenida exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RecursoDTO.class)
                    )
            )
    })
    public ResponseEntity<List<RecursoDTO>> getAllRecursos() {
        log.debug("GET /api/v1/recursos - Obteniendo todos los recursos");

        List<RecursoDTO> recursos = recursoService.getAllRecursos();
        log.debug("Se encontraron {} recursos", recursos.size());
        return ResponseEntity.ok(recursos);
    }

    /**
     * Actualizar recurso existente
     */
    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar recurso",
            description = "Actualiza la información de un recurso existente"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Recurso actualizado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RecursoDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Recurso no encontrado"
            )
    })
    public ResponseEntity<RecursoDTO> updateRecurso(
            @Parameter(description = "ID del recurso a actualizar", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Datos a actualizar del recurso", required = true)
            @RequestBody RecursoDTO recursoDTO
    ) {
        log.info("PUT /api/v1/recursos/{} - Actualizando recurso", id);

        try {
            RecursoDTO updatedRecurso = recursoService.updateRecurso(id, recursoDTO);
            log.info("Recurso actualizado exitosamente ID: {}", id);
            return ResponseEntity.ok(updatedRecurso);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("no encontrado")) {
                log.warn("Recurso no encontrado para actualizar ID: {}", id);
                return ResponseEntity.notFound().build();
            }
            log.warn("Error al actualizar recurso ID {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Eliminar recurso
     */
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar recurso",
            description = "Elimina un recurso del sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Recurso eliminado exitosamente"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Recurso no encontrado"
            )
    })
    public ResponseEntity<Void> deleteRecurso(
            @Parameter(description = "ID del recurso a eliminar", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.info("DELETE /api/v1/recursos/{} - Eliminando recurso", id);

        try {
            recursoService.deleteRecurso(id);
            log.info("Recurso eliminado exitosamente ID: {}", id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.warn("Recurso no encontrado para eliminar ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Buscar recursos por tipo
     */
    @GetMapping("/tipo/{tipo}")
    @Operation(
            summary = "Buscar recursos por tipo",
            description = "Busca recursos por su tipo específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Búsqueda realizada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RecursoDTO.class)
                    )
            )
    })
    public ResponseEntity<List<RecursoDTO>> getRecursosByTipo(
            @Parameter(description = "Tipo del recurso", required = true, example = "SALA_REUNIONES")
            @PathVariable String tipo
    ) {
        log.debug("GET /api/v1/recursos/tipo/{} - Buscando recursos por tipo", tipo);

        List<RecursoDTO> recursos = recursoService.getRecursosByTipo(tipo);
        log.debug("Se encontraron {} recursos del tipo: {}", recursos.size(), tipo);
        return ResponseEntity.ok(recursos);
    }

    /**
     * Obtener recursos disponibles
     */
    @GetMapping("/disponibles")
    @Operation(
            summary = "Recursos disponibles",
            description = "Obtiene todos los recursos disponibles en el sistema"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Lista de recursos disponibles",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = RecursoDTO.class)
            )
    )
    public ResponseEntity<List<RecursoDTO>> getRecursosDisponibles() {
        log.debug("GET /api/v1/recursos/disponibles - Recursos disponibles");

        List<RecursoDTO> recursosDisponibles = recursoService.getRecursosDisponibles();
        log.debug("Se encontraron {} recursos disponibles", recursosDisponibles.size());
        return ResponseEntity.ok(recursosDisponibles);
    }

    /**
     * Buscar recursos por capacidad mínima
     */
    @GetMapping("/capacidad")
    @Operation(
            summary = "Buscar recursos por capacidad mínima",
            description = "Busca recursos con capacidad mayor o igual a la especificada"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Búsqueda realizada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RecursoDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Parámetro de capacidad inválido"
            )
    })
    public ResponseEntity<List<RecursoDTO>> getRecursosByCapacidadMinima(
            @Parameter(description = "Capacidad mínima requerida", required = true, example = "10")
            @RequestParam Integer capacidad
    ) {
        log.debug("GET /api/v1/recursos/capacidad?capacidad={} - Buscando recursos por capacidad mínima", capacidad);

        try {
            List<RecursoDTO> recursos = recursoService.getRecursosByCapacidadMinima(capacidad);
            log.debug("Se encontraron {} recursos con capacidad >= {}", recursos.size(), capacidad);
            return ResponseEntity.ok(recursos);
        } catch (IllegalArgumentException e) {
            log.warn("Parámetro de capacidad inválido: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Buscar recursos por precio máximo por hora
     */
    @GetMapping("/precio-maximo")
    @Operation(
            summary = "Buscar recursos por precio máximo por hora",
            description = "Busca recursos con precio por hora menor o igual al especificado"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Búsqueda realizada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RecursoDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Parámetro de precio inválido"
            )
    })
    public ResponseEntity<List<RecursoDTO>> getRecursosByPrecioHoraMaximo(
            @Parameter(description = "Precio máximo por hora", required = true, example = "50.00")
            @RequestParam BigDecimal precioMaximo
    ) {
        log.debug("GET /api/v1/recursos/precio-maximo?precioMaximo={} - Buscando recursos por precio máximo", precioMaximo);

        try {
            List<RecursoDTO> recursos = recursoService.getRecursosByPrecioHoraMaximo(precioMaximo);
            log.debug("Se encontraron {} recursos con precio <= {}", recursos.size(), precioMaximo);
            return ResponseEntity.ok(recursos);
        } catch (IllegalArgumentException e) {
            log.warn("Parámetro de precio inválido: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Verificar disponibilidad de recurso en fechas específicas
     */
    @GetMapping("/{id}/disponibilidad")
    @Operation(
            summary = "Verificar disponibilidad de recurso",
            description = "Verifica si un recurso está disponible en las fechas especificadas"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Verificación realizada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Boolean.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Parámetros de fecha inválidos"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Recurso no encontrado"
            )
    })
    public ResponseEntity<Boolean> isRecursoDisponible(
            @Parameter(description = "ID del recurso", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Fecha y hora de inicio", required = true, example = "2024-01-01T10:00:00")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @Parameter(description = "Fecha y hora de fin", required = true, example = "2024-01-01T12:00:00")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin
    ) {
        log.debug("GET /api/v1/recursos/{}/disponibilidad - Verificando disponibilidad", id);

        try {
            boolean disponible = recursoService.isRecursoDisponible(id, inicio, fin);
            log.debug("Recurso {} disponible en el rango {} - {}: {}", id, inicio, fin, disponible);
            return ResponseEntity.ok(disponible);
        } catch (IllegalArgumentException e) {
            log.warn("Parámetros de fecha inválidos: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            log.warn("Recurso no encontrado ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtener recursos con reservas activas
     */
    @GetMapping("/con-reservas-activas")
    @Operation(
            summary = "Recursos con reservas activas",
            description = "Obtiene todos los recursos que tienen reservas activas"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Lista de recursos con reservas activas",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = RecursoDTO.class)
            )
    )
    public ResponseEntity<List<RecursoDTO>> getRecursosConReservasActivas() {
        log.debug("GET /api/v1/recursos/con-reservas-activas - Recursos con reservas activas");

        List<RecursoDTO> recursos = recursoService.getRecursosConReservasActivas();
        log.debug("Se encontraron {} recursos con reservas activas", recursos.size());
        return ResponseEntity.ok(recursos);
    }

    /**
     * Obtener total de recursos
     */
    @GetMapping("/count")
    @Operation(
            summary = "Total de recursos",
            description = "Obtiene el número total de recursos en el sistema"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Número total de recursos",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = Long.class)
            )
    )
    public ResponseEntity<Long> getTotalRecursosCount() {
        log.debug("GET /api/v1/recursos/count - Total de recursos");

        long total = recursoService.getTotalRecursosCount();
        log.debug("Total de recursos: {}", total);
        return ResponseEntity.ok(total);
    }

    /**
     * Obtener conteo de recursos por tipo
     */
    @GetMapping("/count/tipo/{tipo}")
    @Operation(
            summary = "Conteo de recursos por tipo",
            description = "Obtiene el número de recursos de un tipo específico"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Número de recursos del tipo especificado",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = Long.class)
            )
    )
    public ResponseEntity<Long> getRecursosCountByTipo(
            @Parameter(description = "Tipo del recurso", required = true, example = "SALA_REUNIONES")
            @PathVariable String tipo
    ) {
        log.debug("GET /api/v1/recursos/count/tipo/{} - Conteo de recursos por tipo", tipo);

        long count = recursoService.getRecursosCountByTipo(tipo);
        log.debug("Recursos del tipo {}: {}", tipo, count);
        return ResponseEntity.ok(count);
    }

    /**
     * Obtener recursos más reservados
     */
    @GetMapping("/mas-reservados")
    @Operation(
            summary = "Recursos más reservados",
            description = "Obtiene los recursos más reservados, limitado por el parámetro especificado"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de recursos más reservados",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RecursoDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Parámetro limit inválido"
            )
    })
    public ResponseEntity<List<RecursoDTO>> getRecursosMasReservados(
            @Parameter(description = "Número máximo de recursos a retornar", required = false, example = "10")
            @RequestParam(defaultValue = "10") int limit
    ) {
        log.debug("GET /api/v1/recursos/mas-reservados?limit={} - Recursos más reservados", limit);

        try {
            List<RecursoDTO> recursos = recursoService.getRecursosMasReservados(limit);
            log.debug("Se encontraron {} recursos más reservados", recursos.size());
            return ResponseEntity.ok(recursos);
        } catch (IllegalArgumentException e) {
            log.warn("Parámetro limit inválido: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
}
