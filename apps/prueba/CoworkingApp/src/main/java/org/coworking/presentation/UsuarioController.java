package org.coworking.presentation;

import org.coworking.domain.dto.UsuarioDTO;
import org.coworking.domain.service.UsuarioService;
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
 * Controlador REST para operaciones de usuarios
 */
@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Usuarios", description = "Operaciones CRUD para gestión de usuarios")
@CrossOrigin(origins = "*")
public class UsuarioController {

    private final UsuarioService usuarioService;

    /**
     * Crear un nuevo usuario
     */
    @PostMapping
    @Operation(
            summary = "Crear nuevo usuario",
            description = "Crea un nuevo usuario en el sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Usuario creado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UsuarioDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos o email ya existe",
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
    public ResponseEntity<UsuarioDTO> createUsuario(
            @Parameter(description = "Datos del usuario a crear", required = true)
            @RequestBody UsuarioDTO usuarioDTO
    ) {
        log.info("POST /api/v1/usuarios - Creando usuario: {}", usuarioDTO.getNombre());

        try {
            UsuarioDTO createdUsuario = usuarioService.createUsuario(usuarioDTO);
            log.info("Usuario creado exitosamente con ID: {}", createdUsuario.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(createdUsuario);
        } catch (IllegalArgumentException e) {
            log.warn("Error de validación al crear usuario: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Obtener usuario por ID
     */
    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar usuario por ID",
            description = "Obtiene la información completa de un usuario"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuario encontrado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UsuarioDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuario no encontrado"
            )
    })
    public ResponseEntity<UsuarioDTO> getUsuarioById(
            @Parameter(description = "ID del usuario", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.debug("GET /api/v1/usuarios/{} - Buscando usuario", id);

        try {
            UsuarioDTO usuario = usuarioService.getUsuarioById(id);
            return ResponseEntity.ok(usuario);
        } catch (RuntimeException e) {
            log.warn("Usuario no encontrado con ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtener todos los usuarios
     */
    @GetMapping
    @Operation(
            summary = "Listar todos los usuarios",
            description = "Obtiene la lista completa de usuarios"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de usuarios obtenida exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UsuarioDTO.class)
                    )
            )
    })
    public ResponseEntity<List<UsuarioDTO>> getAllUsuarios() {
        log.debug("GET /api/v1/usuarios - Obteniendo todos los usuarios");

        List<UsuarioDTO> usuarios = usuarioService.getAllUsuarios();
        log.debug("Se encontraron {} usuarios", usuarios.size());
        return ResponseEntity.ok(usuarios);
    }

    /**
     * Actualizar usuario existente
     */
    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar usuario",
            description = "Actualiza la información de un usuario existente"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuario actualizado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UsuarioDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuario no encontrado"
            )
    })
    public ResponseEntity<UsuarioDTO> updateUsuario(
            @Parameter(description = "ID del usuario a actualizar", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Datos a actualizar del usuario", required = true)
            @RequestBody UsuarioDTO usuarioDTO
    ) {
        log.info("PUT /api/v1/usuarios/{} - Actualizando usuario", id);

        try {
            UsuarioDTO updatedUsuario = usuarioService.updateUsuario(id, usuarioDTO);
            log.info("Usuario actualizado exitosamente ID: {}", id);
            return ResponseEntity.ok(updatedUsuario);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("no encontrado")) {
                log.warn("Usuario no encontrado para actualizar ID: {}", id);
                return ResponseEntity.notFound().build();
            }
            log.warn("Error al actualizar usuario ID {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Eliminar usuario
     */
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar usuario",
            description = "Elimina un usuario del sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Usuario eliminado exitosamente"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuario no encontrado"
            )
    })
    public ResponseEntity<Void> deleteUsuario(
            @Parameter(description = "ID del usuario a eliminar", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.info("DELETE /api/v1/usuarios/{} - Eliminando usuario", id);

        try {
            usuarioService.deleteUsuario(id);
            log.info("Usuario eliminado exitosamente ID: {}", id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.warn("Usuario no encontrado para eliminar ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Buscar usuarios por nombre
     */
    @GetMapping("/search")
    @Operation(
            summary = "Buscar usuarios por nombre",
            description = "Busca usuarios que contengan el texto especificado en su nombre"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Búsqueda realizada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UsuarioDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Parámetro de búsqueda inválido"
            )
    })
    public ResponseEntity<List<UsuarioDTO>> searchUsuariosByNombre(
            @Parameter(description = "Texto a buscar en el nombre", required = true, example = "Juan")
            @RequestParam String nombre
    ) {
        log.debug("GET /api/v1/usuarios/search?nombre={} - Buscando usuarios", nombre);

        try {
            List<UsuarioDTO> usuarios = usuarioService.searchUsuariosByNombre(nombre);
            log.debug("Se encontraron {} usuarios con nombre conteniendo: {}", usuarios.size(), nombre);
            return ResponseEntity.ok(usuarios);
        } catch (IllegalArgumentException e) {
            log.warn("Parámetro de búsqueda inválido: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Obtener usuario por email
     */
    @GetMapping("/email/{email}")
    @Operation(
            summary = "Buscar usuario por email",
            description = "Obtiene el usuario con el email especificado"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuario encontrado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UsuarioDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuario no encontrado"
            )
    })
    public ResponseEntity<UsuarioDTO> getUsuarioByEmail(
            @Parameter(description = "Email del usuario", required = true, example = "juan@email.com")
            @PathVariable String email
    ) {
        log.debug("GET /api/v1/usuarios/email/{} - Buscando usuario por email", email);

        try {
            UsuarioDTO usuario = usuarioService.getUsuarioByEmail(email);
            return ResponseEntity.ok(usuario);
        } catch (RuntimeException e) {
            log.warn("Usuario no encontrado con email: {}", email);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtener usuarios activos
     */
    @GetMapping("/activos")
    @Operation(
            summary = "Usuarios activos",
            description = "Obtiene todos los usuarios activos en el sistema"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Lista de usuarios activos",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = UsuarioDTO.class)
            )
    )
    public ResponseEntity<List<UsuarioDTO>> getUsuariosActivos() {
        log.debug("GET /api/v1/usuarios/activos - Usuarios activos");

        List<UsuarioDTO> usuariosActivos = usuarioService.getUsuariosActivos();
        log.debug("Se encontraron {} usuarios activos", usuariosActivos.size());
        return ResponseEntity.ok(usuariosActivos);
    }

    /**
     * Obtener usuarios inactivos
     */
    @GetMapping("/inactivos")
    @Operation(
            summary = "Usuarios inactivos",
            description = "Obtiene todos los usuarios inactivos en el sistema"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Lista de usuarios inactivos",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = UsuarioDTO.class)
            )
    )
    public ResponseEntity<List<UsuarioDTO>> getUsuariosInactivos() {
        log.debug("GET /api/v1/usuarios/inactivos - Usuarios inactivos");

        List<UsuarioDTO> usuariosInactivos = usuarioService.getUsuariosInactivos();
        log.debug("Se encontraron {} usuarios inactivos", usuariosInactivos.size());
        return ResponseEntity.ok(usuariosInactivos);
    }

    /**
     * Obtener total de usuarios
     */
    @GetMapping("/count")
    @Operation(
            summary = "Total de usuarios",
            description = "Obtiene el número total de usuarios en el sistema"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Número total de usuarios",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = Long.class)
            )
    )
    public ResponseEntity<Long> getTotalUsuariosCount() {
        log.debug("GET /api/v1/usuarios/count - Total de usuarios");

        long total = usuarioService.getTotalUsuariosCount();
        log.debug("Total de usuarios: {}", total);
        return ResponseEntity.ok(total);
    }

}
