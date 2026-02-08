package com.rafaelperez.tiendaonline.presentationLayer.controller;

import com.rafaelperez.tiendaonline.businessLayer.dto.ProductCreateDTO;
import com.rafaelperez.tiendaonline.businessLayer.dto.ProductDTO;
import com.rafaelperez.tiendaonline.businessLayer.dto.ProductUpdateDTO;
import com.rafaelperez.tiendaonline.businessLayer.service.ProductService;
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
 * Controlador REST para operaciones de productos
 *
 * CARACTERÍSTICAS ESPECIALES:
 * - Endpoints con filtros múltiples (precio, stock, vendedor)
 * - Operaciones de inventario (stock)
 * - Búsquedas y ordenamientos
 * - Cálculos de negocio (valor inventario)
 */
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Productos", description = "Operaciones CRUD para gestión de productos e inventario")
@CrossOrigin(origins = "*")
public class ProductController {
    private final ProductService productService;

    /**
     * Crear un nuevo producto
     */
    @PostMapping
    @Operation(
            summary = "Crear nuevo producto",
            description = "Crea un nuevo producto asociado a un vendedor existente"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Producto creado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ProductDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos o vendedor no existe",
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
    public ResponseEntity<ProductDTO> createProduct(
            @Parameter(description = "Datos del producto a crear", required = true)
            @RequestBody ProductCreateDTO createDTO
    ) {
        log.info("POST /api/v1/products - Creando producto: {}", createDTO.getName());

        try {
            ProductDTO createdProduct = productService.createProduct(createDTO);
            log.info("Producto creado exitosamente con ID: {}", createdProduct.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
        } catch (IllegalArgumentException e) {
            log.warn("Error de validación al crear producto: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Obtener producto por ID
     */
    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar producto por ID",
            description = "Obtiene la información completa de un producto incluyendo datos del vendedor"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Producto encontrado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ProductDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Producto no encontrado"
            )
    })
    public ResponseEntity<ProductDTO> getProductById(
            @Parameter(description = "ID del producto", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.debug("GET /api/v1/products/{} - Buscando producto", id);

        try {
            ProductDTO product = productService.getProductById(id);
            return ResponseEntity.ok(product);
        } catch (RuntimeException e) {
            log.warn("Producto no encontrado con ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtener todos los productos
     */
    @GetMapping
    @Operation(
            summary = "Listar todos los productos",
            description = "Obtiene la lista completa de productos con información del vendedor"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de productos obtenida exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ProductDTO.class)
                    )
            )
    })
    public ResponseEntity<List<ProductDTO>> getAllProducts() {
        log.debug("GET /api/v1/products - Obteniendo todos los productos");

        List<ProductDTO> products = productService.getAllProducts();
        log.debug("Se encontraron {} productos", products.size());
        return ResponseEntity.ok(products);
    }

    /**
     * Actualizar producto existente
     */
    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar producto",
            description = "Actualiza la información de un producto. No se puede cambiar el vendedor."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Producto actualizado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ProductDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Producto no encontrado"
            )
    })
    public ResponseEntity<ProductDTO> updateProduct(
            @Parameter(description = "ID del producto a actualizar", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Datos a actualizar del producto", required = true)
            @RequestBody ProductUpdateDTO updateDTO
    ) {
        log.info("PUT /api/v1/products/{} - Actualizando producto", id);

        try {
            ProductDTO updatedProduct = productService.updateProduct(id, updateDTO);
            log.info("Producto actualizado exitosamente ID: {}", id);
            return ResponseEntity.ok(updatedProduct);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("no encontrado")) {
                log.warn("Producto no encontrado para actualizar ID: {}", id);
                return ResponseEntity.notFound().build();
            }
            log.warn("Error al actualizar producto ID {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Eliminar producto
     */
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar producto",
            description = "Elimina un producto del sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Producto eliminado exitosamente"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Producto no encontrado"
            )
    })
    public ResponseEntity<Void> deleteProduct(
            @Parameter(description = "ID del producto a eliminar", required = true, example = "1")
            @PathVariable Long id
    ) {
        log.info("DELETE /api/v1/products/{} - Eliminando producto", id);

        try {
            productService.deleteProduct(id);
            log.info("Producto eliminado exitosamente ID: {}", id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.warn("Producto no encontrado para eliminar ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Buscar productos por vendedor
     */
    @GetMapping("/seller/{sellerId}")
    @Operation(
            summary = "Productos por vendedor",
            description = "Obtiene todos los productos de un vendedor específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de productos del vendedor",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ProductDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Vendedor no encontrado"
            )
    })
    public ResponseEntity<List<ProductDTO>> getProductsBySeller(
            @Parameter(description = "ID del vendedor", required = true, example = "1")
            @PathVariable Long sellerId
    ) {
        log.debug("GET /api/v1/products/seller/{} - Productos por vendedor", sellerId);

        try {
            List<ProductDTO> products = productService.getProductsBySeller(sellerId);
            log.debug("Se encontraron {} productos del vendedor {}", products.size(), sellerId);
            return ResponseEntity.ok(products);
        } catch (RuntimeException e) {
            log.warn("Vendedor no encontrado ID: {}", sellerId);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Buscar productos por nombre
     */
    @GetMapping("/search")
    @Operation(
            summary = "Buscar productos por nombre",
            description = "Busca productos que contengan el texto especificado en su nombre"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Búsqueda realizada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ProductDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Parámetro de búsqueda inválido"
            )
    })
    public ResponseEntity<List<ProductDTO>> searchProductsByName(
            @Parameter(description = "Texto a buscar en el nombre", required = true, example = "Laptop")
            @RequestParam String name
    ) {
        log.debug("GET /api/v1/products/search?name={} - Buscando productos", name);

        try {
            List<ProductDTO> products = productService.searchProductsByName(name);
            log.debug("Se encontraron {} productos con nombre conteniendo: {}", products.size(), name);
            return ResponseEntity.ok(products);
        } catch (IllegalArgumentException e) {
            log.warn("Parámetro de búsqueda inválido: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Obtener productos disponibles
     */
    @GetMapping("/available")
    @Operation(
            summary = "Productos disponibles",
            description = "Obtiene todos los productos que tienen stock disponible"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Lista de productos disponibles",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ProductDTO.class)
            )
    )
    public ResponseEntity<List<ProductDTO>> getAvailableProducts() {
        log.debug("GET /api/v1/products/available - Productos disponibles");

        List<ProductDTO> availableProducts = productService.getAvailableProducts();
        log.debug("Se encontraron {} productos disponibles", availableProducts.size());
        return ResponseEntity.ok(availableProducts);
    }

    /**
     * Obtener productos agotados
     */
    @GetMapping("/out-of-stock")
    @Operation(
            summary = "Productos agotados",
            description = "Obtiene todos los productos que no tienen stock disponible"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Lista de productos agotados",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ProductDTO.class)
            )
    )
    public ResponseEntity<List<ProductDTO>> getOutOfStockProducts() {
        log.debug("GET /api/v1/products/out-of-stock - Productos agotados");

        List<ProductDTO> outOfStockProducts = productService.getOutOfStockProducts();
        log.debug("Se encontraron {} productos agotados", outOfStockProducts.size());
        return ResponseEntity.ok(outOfStockProducts);
    }

    /**
     * Buscar productos en rango de precios
     */
    @GetMapping("/price-range")
    @Operation(
            summary = "Productos por rango de precios",
            description = "Busca productos dentro de un rango de precios específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de productos en el rango",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ProductDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Rango de precios inválido"
            )
    })
    public ResponseEntity<List<ProductDTO>> getProductsByPriceRange(
            @Parameter(description = "Precio mínimo", required = true, example = "100000")
            @RequestParam BigDecimal minPrice,
            @Parameter(description = "Precio máximo", required = true, example = "500000")
            @RequestParam BigDecimal maxPrice
    ) {
        log.debug("GET /api/v1/products/price-range?minPrice={}&maxPrice={}", minPrice, maxPrice);

        try {
            List<ProductDTO> products = productService.getProductsByPriceRange(minPrice, maxPrice);
            log.debug("Se encontraron {} productos en rango ${}-${}", products.size(), minPrice, maxPrice);
            return ResponseEntity.ok(products);
        } catch (IllegalArgumentException e) {
            log.warn("Rango de precios inválido: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Actualizar stock de producto
     */
    @PutMapping("/{id}/stock")
    @Operation(
            summary = "Actualizar stock de producto",
            description = "Establece un nuevo valor de stock para el producto"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Stock actualizado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ProductDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Stock inválido (no puede ser negativo)"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Producto no encontrado"
            )
    })
    public ResponseEntity<ProductDTO> updateProductStock(
            @Parameter(description = "ID del producto", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Nuevo valor de stock", required = true, example = "50")
            @RequestParam Integer stock
    ) {
        log.info("PUT /api/v1/products/{}/stock?stock={}", id, stock);

        try {
            ProductDTO updatedProduct = productService.updateProductStock(id, stock);
            log.info("Stock actualizado para producto ID: {} a {}", id, stock);
            return ResponseEntity.ok(updatedProduct);
        } catch (IllegalArgumentException e) {
            log.warn("Stock inválido para producto ID {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            log.warn("Producto no encontrado ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }
}