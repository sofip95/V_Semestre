package com.rafaelperez.tiendaonline.presentationLayer.controller;

import com.rafaelperez.tiendaonline.businessLayer.dto.SellerCreateDTO;
import com.rafaelperez.tiendaonline.businessLayer.dto.SellerDTO;
import com.rafaelperez.tiendaonline.businessLayer.dto.SellerUpdateDTO;
import com.rafaelperez.tiendaonline.businessLayer.service.SellerService;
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
 * Controlador REST para operaciones de vendedores
 *
 * RESPONSABILIDADES:
 * - Exponer endpoints REST para vendedores
 * - Validar requests HTTP
 * - Manejar responses y códigos de estado
 * - Documentar API con Swagger/OpenAPI
 * - Delegar lógica de negocio al Service
 */
@RestController
@RequestMapping("/api/v1/sellers")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Vendedores", description = "Operaciones CRUD para gestión de vendedores")
@CrossOrigin(origins = "*")
public class SellerController {

    private final SellerService sellerService;

    /**
     * Crear un nuevo vendedor
     */
    @PostMapping
    @Operation(
            summary = "Crear nuevo vendedor",
            description = "Crea un nuevo vendedor en el sistema con validación de email único"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Vendedor creado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SellerDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos o email duplicado",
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
    public ResponseEntity<SellerDTO> createSeller(
            @Parameter(description = "Datos del vendedor a crear", required = true)
            @RequestBody SellerCreateDTO createDTO
    ) {
        log.info("POST /api/v1/sellers - Creando vendedor: {}", createDTO.getEmail());

        try {
            SellerDTO createdSeller = sellerService.createSeller(createDTO);
            log.info("Vendedor creado exitosamente con ID: {}", createdSeller.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(createdSeller);
        } catch (IllegalArgumentException e) {
            log.warn("Error de validación al crear vendedor: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Obtener vendedor por ID
     */
    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar vendedor por ID",
            description = "Obtiene la información completa de un vendedor específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Vendedor encontrado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SellerDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Vendedor no encontrado"
            )
    })
    public ResponseEntity<SellerDTO> getSellerById(
            @Parameter(description = "ID del vendedor", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.debug("GET /api/v1/sellers/{} - Buscando vendedor", id);

        try {
            SellerDTO seller = sellerService.getSellerById(id);
            return ResponseEntity.ok(seller);
        } catch (RuntimeException e) {
            log.warn("Vendedor no encontrado con ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtener todos los vendedores
     */
    @GetMapping
    @Operation(
            summary = "Listar todos los vendedores",
            description = "Obtiene la lista completa de vendedores registrados en el sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de vendedores obtenida exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SellerDTO.class)
                    )
            )
    })
    public ResponseEntity<List<SellerDTO>> getAllSellers() {
        log.debug("GET /api/v1/sellers - Obteniendo todos los vendedores");

        List<SellerDTO> sellers = sellerService.getAllSellers();
        log.debug("Se encontraron {} vendedores", sellers.size());
        return ResponseEntity.ok(sellers);
    }

    /**
     * Actualizar vendedor existente
     */
    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar vendedor",
            description = "Actualiza la información de un vendedor existente. El email no se puede modificar."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Vendedor actualizado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SellerDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Vendedor no encontrado"
            )
    })
    public ResponseEntity<SellerDTO> updateSeller(
            @Parameter(description = "ID del vendedor a actualizar", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Datos a actualizar del vendedor", required = true)
            @RequestBody SellerUpdateDTO updateDTO
    ) {
        log.info("PUT /api/v1/sellers/{} - Actualizando vendedor", id);

        try {
            SellerDTO updatedSeller = sellerService.updateSeller(id, updateDTO);
            log.info("Vendedor actualizado exitosamente ID: {}", id);
            return ResponseEntity.ok(updatedSeller);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("no encontrado")) {
                log.warn("Vendedor no encontrado para actualizar ID: {}", id);
                return ResponseEntity.notFound().build();
            }
            log.warn("Error al actualizar vendedor ID {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Eliminar vendedor
     */
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar vendedor",
            description = "Elimina un vendedor del sistema. No se puede eliminar si tiene productos asociados."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Vendedor eliminado exitosamente"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Vendedor no encontrado"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "No se puede eliminar: vendedor tiene productos asociados"
            )
    })
    public ResponseEntity<Void> deleteSeller(
            @Parameter(description = "ID del vendedor a eliminar", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.info("DELETE /api/v1/sellers/{} - Eliminando vendedor", id);

        try {
            sellerService.deleteSeller(id);
            log.info("Vendedor eliminado exitosamente ID: {}", id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            if (e.getMessage().contains("no encontrado")) {
                log.warn("Vendedor no encontrado para eliminar ID: {}", id);
                return ResponseEntity.notFound().build();
            } else if (e.getMessage().contains("producto")) {
                log.warn("Intento de eliminar vendedor con productos ID: {}", id);
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }
            log.error("Error al eliminar vendedor ID {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Buscar vendedor por email
     */
    @GetMapping("/email/{email}")
    @Operation(
            summary = "Buscar vendedor por email",
            description = "Obtiene un vendedor específico por su dirección de email"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Vendedor encontrado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SellerDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Vendedor no encontrado con ese email"
            )
    })
    public ResponseEntity<SellerDTO> getSellerByEmail(
            @Parameter(description = "Email del vendedor", required = true, example = "maria.gonzalez@techstore.com")
            @PathVariable String email
    ) {
        log.debug("GET /api/v1/sellers/email/{} - Buscando vendedor por email", email);

        try {
            SellerDTO seller = sellerService.getSellerByEmail(email);
            return ResponseEntity.ok(seller);
        } catch (RuntimeException e) {
            log.warn("Vendedor no encontrado con email: {}", email);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Buscar vendedores por nombre
     */
    @GetMapping("/search")
    @Operation(
            summary = "Buscar vendedores por nombre",
            description = "Busca vendedores que contengan el texto especificado en su nombre"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Búsqueda realizada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SellerDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Parámetro de búsqueda inválido"
            )
    })
    public ResponseEntity<List<SellerDTO>> searchSellersByName(
            @Parameter(description = "Texto a buscar en el nombre", required = true, example = "María")
            @RequestParam String name
    ) {
        log.debug("GET /api/v1/sellers/search?name={} - Buscando vendedores por nombre", name);

        try {
            List<SellerDTO> sellers = sellerService.searchSellersByName(name);
            log.debug("Se encontraron {} vendedores con nombre conteniendo: {}", sellers.size(), name);
            return ResponseEntity.ok(sellers);
        } catch (IllegalArgumentException e) {
            log.warn("Parámetro de búsqueda inválido: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Obtener vendedores activos (con productos)
     */
    @GetMapping("/active")
    @Operation(
            summary = "Listar vendedores activos",
            description = "Obtiene la lista de vendedores que tienen al menos un producto registrado"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Lista de vendedores activos",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = SellerDTO.class)
            )
    )
    public ResponseEntity<List<SellerDTO>> getActiveSellers() {
        log.debug("GET /api/v1/sellers/active - Obteniendo vendedores activos");

        List<SellerDTO> activeSellers = sellerService.getActiveSellers();
        log.debug("Se encontraron {} vendedores activos", activeSellers.size());
        return ResponseEntity.ok(activeSellers);
    }

    /**
     * Obtener vendedores inactivos (sin productos)
     */
    @GetMapping("/inactive")
    @Operation(
            summary = "Listar vendedores inactivos",
            description = "Obtiene la lista de vendedores que no tienen productos registrados"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Lista de vendedores inactivos",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = SellerDTO.class)
            )
    )
    public ResponseEntity<List<SellerDTO>> getInactiveSellers() {
        log.debug("GET /api/v1/sellers/inactive - Obteniendo vendedores inactivos");

        List<SellerDTO> inactiveSellers = sellerService.getInactiveSellers();
        log.debug("Se encontraron {} vendedores inactivos", inactiveSellers.size());
        return ResponseEntity.ok(inactiveSellers);
    }

    /**
     * Verificar disponibilidad de email
     */
    @GetMapping("/email/{email}/available")
    @Operation(
            summary = "Verificar disponibilidad de email",
            description = "Verifica si un email está disponible para registro"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Verificación realizada",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Boolean.class)
                    )
            )
    })
    public ResponseEntity<Boolean> isEmailAvailable(
            @Parameter(description = "Email a verificar", required = true, example = "nuevo@ejemplo.com")
            @PathVariable String email
    ) {
        log.debug("GET /api/v1/sellers/email/{}/available - Verificando disponibilidad", email);

        boolean isAvailable = !sellerService.isEmailTaken(email);
        return ResponseEntity.ok(isAvailable);
    }

    /**
     * Obtener estadísticas del vendedor
     */
    @GetMapping("/{id}/stats")
    @Operation(
            summary = "Estadísticas del vendedor",
            description = "Obtiene estadísticas básicas de un vendedor (número de productos)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Estadísticas obtenidas",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Long.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Vendedor no encontrado"
            )
    })
    public ResponseEntity<Long> getSellerStats(
            @Parameter(description = "ID del vendedor", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.debug("GET /api/v1/sellers/{}/stats - Obteniendo estadísticas", id);

        try {
            Long productCount = sellerService.getSellerProductCount(id);
            return ResponseEntity.ok(productCount);
        } catch (RuntimeException e) {
            log.warn("Vendedor no encontrado para estadísticas ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }
}
