package com.rafaelperez.tiendaonline.businessLayer.service;

import com.rafaelperez.tiendaonline.businessLayer.dto.ProductCreateDTO;
import com.rafaelperez.tiendaonline.businessLayer.dto.ProductDTO;
import com.rafaelperez.tiendaonline.businessLayer.dto.ProductUpdateDTO;

import java.math.BigDecimal;
import java.util.List;

/**
 * Interfaz del servicio de productos
 *
 * DESCRIPCION:
 * - Validar relación con vendedores
 * - Manejar lógica de inventario (stock)
 * - Cálculos de precios y valores
 * - Filtros y búsquedas complejas
 * - Reglas de negocio específicas de productos
 */
public interface ProductService {

    /**
     * Crear un nuevo producto
     *
     * VALIDACIONES DE NEGOCIO:
     * - Vendedor debe existir
     * - Precio debe ser positivo
     * - Stock no puede ser negativo
     * - Datos obligatorios completos
     *
     * @param createDTO Datos del producto a crear
     * @return DTO del producto creado con ID generado
     * @throws IllegalArgumentException Si los datos no son válidos
     * @throws RuntimeException Si el vendedor no existe
     */
    ProductDTO createProduct(ProductCreateDTO createDTO);

    /**
     * Buscar producto por ID
     *
     * @param id ID del producto
     * @return DTO del producto con información del vendedor
     * @throws RuntimeException Si el producto no existe
     */
    ProductDTO getProductById(Long id);

    /**
     * Buscar todos los productos
     *
     * @return Lista de todos los productos con información del vendedor
     */
    List<ProductDTO> getAllProducts();

    /**
     * Actualizar producto existente
     *
     * RESTRICCIONES:
     * - No se puede cambiar de vendedor
     * - Validar nuevos datos
     * - Mantener consistencia de stock
     *
     * @param id ID del producto a actualizar
     * @param updateDTO Datos a actualizar
     * @return DTO del producto actualizado
     * @throws RuntimeException Si el producto no existe
     */
    ProductDTO updateProduct(Long id, ProductUpdateDTO updateDTO);

    /**
     * Eliminar producto
     *
     * @param id ID del producto a eliminar
     * @throws RuntimeException Si el producto no existe
     */
    void deleteProduct(Long id);

    /**
     * Buscar productos por vendedor
     *
     * @param sellerId ID del vendedor
     * @return Lista de productos del vendedor
     */
    List<ProductDTO> getProductsBySeller(Long sellerId);

    /**
     * Buscar productos por nombre (contiene texto)
     *
     * @param name Texto a buscar en el nombre
     * @return Lista de productos que coinciden
     */
    List<ProductDTO> searchProductsByName(String name);

    /**
     * Obtener productos disponibles (con stock)
     *
     * @return Lista de productos con stock > 0
     */
    List<ProductDTO> getAvailableProducts();

    /**
     * Obtener productos agotados
     *
     * @return Lista de productos con stock = 0
     */
    List<ProductDTO> getOutOfStockProducts();

    /**
     * Buscar productos en rango de precios
     *
     * @param minPrice Precio mínimo
     * @param maxPrice Precio máximo
     * @return Lista de productos en el rango
     */
    List<ProductDTO> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice);

    /**
     * Buscar productos más baratos que un precio
     *
     * @param price Precio máximo
     * @return Lista de productos con precio menor
     */
    List<ProductDTO> getProductsCheaperThan(BigDecimal price);

    /**
     * Buscar productos más caros que un precio
     *
     * @param price Precio mínimo
     * @return Lista de productos con precio mayor
     */
    List<ProductDTO> getProductsMoreExpensiveThan(BigDecimal price);

    /**
     * Obtener productos disponibles de un vendedor
     *
     * @param sellerId ID del vendedor
     * @return Lista de productos del vendedor con stock
     */
    List<ProductDTO> getAvailableProductsBySeller(Long sellerId);

    /**
     * Obtener productos ordenados por precio (ascendente)
     *
     * @return Lista ordenada de menor a mayor precio
     */
    List<ProductDTO> getProductsOrderedByPriceAsc();

    /**
     * Obtener productos ordenados por precio (descendente)
     *
     * @return Lista ordenada de mayor a menor precio
     */
    List<ProductDTO> getProductsOrderedByPriceDesc();

    /**
     * Obtener productos más recientes
     *
     * @return Lista ordenada por fecha de creación (más recientes primero)
     */
    List<ProductDTO> getLatestProducts();

    /**
     * Obtener productos disponibles ordenados por precio
     *
     * @return Lista de productos con stock ordenada por precio
     */
    List<ProductDTO> getAvailableProductsOrderedByPrice();

    /**
     * Obtener productos de un vendedor ordenados por precio
     *
     * @param sellerId ID del vendedor
     * @return Lista de productos del vendedor ordenada por precio
     */
    List<ProductDTO> getProductsBySellerOrderedByPrice(Long sellerId);

    /**
     * Calcular valor total del inventario de un vendedor
     *
     * @param sellerId ID del vendedor
     * @return Valor total (precio * stock) de todos los productos
     */
    BigDecimal calculateSellerInventoryValue(Long sellerId);

    /**
     * Obtener productos con stock bajo
     *
     * @return Lista de productos que necesitan reposición
     */
    List<ProductDTO> getLowStockProducts();

    /**
     * Actualizar stock de un producto
     *
     * REGLAS DE NEGOCIO:
     * - Stock no puede ser negativo
     * - Registrar movimiento de inventario
     *
     * @param productId ID del producto
     * @param newStock Nuevo valor de stock
     * @return DTO del producto actualizado
     */
    ProductDTO updateProductStock(Long productId, Integer newStock);

    /**
     * Reducir stock de un producto (para ventas)
     *
     * @param productId ID del producto
     * @param quantity Cantidad a reducir
     * @return DTO del producto actualizado
     * @throws IllegalArgumentException Si no hay suficiente stock
     */
    ProductDTO reduceProductStock(Long productId, Integer quantity);

    /**
     * Aumentar stock de un producto (para reposiciones)
     *
     * @param productId ID del producto
     * @param quantity Cantidad a agregar
     * @return DTO del producto actualizado
     */
    ProductDTO increaseProductStock(Long productId, Integer quantity);

    /**
     * Obtener total de productos en el sistema
     *
     * @return Número total de productos
     */
    long getTotalProductsCount();

    /**
     * Obtener conteo de productos por vendedor
     *
     * @param sellerId ID del vendedor
     * @return Número de productos del vendedor
     */
    long getProductCountBySeller(Long sellerId);
}