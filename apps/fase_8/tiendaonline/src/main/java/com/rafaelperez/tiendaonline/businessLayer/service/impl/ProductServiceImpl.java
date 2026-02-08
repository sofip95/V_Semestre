package com.rafaelperez.tiendaonline.businessLayer.service.impl;

import com.rafaelperez.tiendaonline.businessLayer.dto.ProductCreateDTO;
import com.rafaelperez.tiendaonline.businessLayer.dto.ProductDTO;
import com.rafaelperez.tiendaonline.businessLayer.dto.ProductUpdateDTO;
import com.rafaelperez.tiendaonline.businessLayer.service.ProductService;
import com.rafaelperez.tiendaonline.businessLayer.service.SellerService;
import com.rafaelperez.tiendaonline.persistenceLayer.dao.ProductDAO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Implementación del servicio de productos
 *
 * DEPENDENCIAS:
 * - ProductDAO: Para operaciones de persistencia
 * - SellerService: Para validar que el vendedor existe
 *
 * CARACTERÍSTICAS ESPECIALES:
 * - Manejo de inventario (stock)
 * - Validaciones de relaciones (vendedor debe existir)
 * - Cálculos de valores y precios
 * - Operaciones de stock (aumentar/reducir)
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductDAO productDAO;
    private final SellerService sellerService;

    /**
     * Crear un nuevo producto con validaciones completas
     */
    @Override
    public ProductDTO createProduct(ProductCreateDTO createDTO) {
        log.info("Creando nuevo producto: {}", createDTO.getName());

        // Validar datos del producto
        validateProductCreateData(createDTO);

        // Validar que el vendedor existe
        sellerService.getSellerById(createDTO.getSellerId());

        // Crear producto
        ProductDTO createdProduct = productDAO.save(createDTO);
        log.info("Producto creado exitosamente con ID: {}", createdProduct.getId());

        return createdProduct;
    }

    /**
     * Buscar producto por ID
     */
    @Override
    @Transactional(readOnly = true)
    public ProductDTO getProductById(Long id) {
        log.debug("Buscando producto por ID: {}", id);

        return productDAO.findById(id)
                .orElseThrow(() -> {
                    log.warn("Producto no encontrado con ID: {}", id);
                    return new RuntimeException("Producto no encontrado con ID: " + id);
                });
    }

    /**
     * Obtener todos los productos
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getAllProducts() {
        log.debug("Obteniendo todos los productos");
        return productDAO.findAll();
    }

    /**
     * Actualizar producto con validaciones
     */
    @Override
    public ProductDTO updateProduct(Long id, ProductUpdateDTO updateDTO) {
        log.info("Actualizando producto ID: {}", id);

        // Verificar que el producto existe
        getProductById(id);

        // Validar datos de actualización
        validateProductUpdateData(updateDTO);

        // Actualizar
        ProductDTO updatedProduct = productDAO.update(id, updateDTO)
                .orElseThrow(() -> new RuntimeException("Error al actualizar producto"));

        log.info("Producto actualizado exitosamente ID: {}", id);
        return updatedProduct;
    }

    /**
     * Eliminar producto
     */
    @Override
    public void deleteProduct(Long id) {
        log.info("Eliminando producto ID: {}", id);

        // Verificar que el producto existe
        getProductById(id);

        // Eliminar producto
        boolean deleted = productDAO.deleteById(id);
        if (!deleted) {
            throw new RuntimeException("Error al eliminar producto con ID: " + id);
        }

        log.info("Producto eliminado exitosamente ID: {}", id);
    }

    /**
     * Buscar productos por vendedor
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsBySeller(Long sellerId) {
        log.debug("Buscando productos del vendedor ID: {}", sellerId);

        // Validar que el vendedor existe
        sellerService.getSellerById(sellerId);

        return productDAO.findBySellerEntityId(sellerId);
    }

    /**
     * Buscar productos por nombre
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> searchProductsByName(String name) {
        log.debug("Buscando productos por nombre: {}", name);

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de búsqueda no puede estar vacío");
        }

        return productDAO.findByNameContaining(name);
    }

    /**
     * Obtener productos disponibles
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getAvailableProducts() {
        log.debug("Obteniendo productos disponibles");
        return productDAO.findAvailableProducts();
    }

    /**
     * Obtener productos agotados
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getOutOfStockProducts() {
        log.debug("Obteniendo productos agotados");
        return productDAO.findOutOfStockProducts();
    }

    /**
     * Buscar productos en rango de precios
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        log.debug("Buscando productos entre {} y {}", minPrice, maxPrice);

        validatePriceRange(minPrice, maxPrice);

        return productDAO.findByPriceRange(minPrice, maxPrice);
    }

    /**
     * Buscar productos más baratos que un precio
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsCheaperThan(BigDecimal price) {
        validatePrice(price);
        return productDAO.findByPriceLessThan(price);
    }

    /**
     * Buscar productos más caros que un precio
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsMoreExpensiveThan(BigDecimal price) {
        validatePrice(price);
        return productDAO.findByPriceGreaterThan(price);
    }

    /**
     * Obtener productos disponibles de un vendedor
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getAvailableProductsBySeller(Long sellerId) {
        // Validar que el vendedor existe
        sellerService.getSellerById(sellerId);
        return productDAO.findBySellerIdAndWithStock(sellerId);
    }

    /**
     * Obtener productos ordenados por precio (ascendente)
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsOrderedByPriceAsc() {
        return productDAO.findAllOrderByPriceAsc();
    }

    /**
     * Obtener productos ordenados por precio (descendente)
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsOrderedByPriceDesc() {
        return productDAO.findAllOrderByPriceDesc();
    }

    /**
     * Obtener productos más recientes
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getLatestProducts() {
        return productDAO.findLatestProducts();
    }

    /**
     * Obtener productos disponibles ordenados por precio
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getAvailableProductsOrderedByPrice() {
        return productDAO.findAvailableProductsOrderByPrice();
    }

    /**
     * Obtener productos de un vendedor ordenados por precio
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsBySellerOrderedByPrice(Long sellerId) {
        // Validar que el vendedor existe
        sellerService.getSellerById(sellerId);
        return productDAO.findBySellerIdOrderByPrice(sellerId);
    }

    /**
     * Calcular valor total del inventario de un vendedor
     */
    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateSellerInventoryValue(Long sellerId) {
        log.debug("Calculando valor de inventario del vendedor ID: {}", sellerId);

        // Validar que el vendedor existe
        sellerService.getSellerById(sellerId);

        BigDecimal value = productDAO.calculateInventoryValueBySeller(sellerId);
        return value != null ? value : BigDecimal.ZERO;
    }

    /**
     * Obtener productos con stock bajo
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getLowStockProducts() {
        return productDAO.findLowStockProducts();
    }

    /**
     * Actualizar stock de un producto
     */
    @Override
    public ProductDTO updateProductStock(Long productId, Integer newStock) {
        log.info("Actualizando stock del producto ID: {} a {}", productId, newStock);

        if (newStock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }

        // Buscar producto actual
        ProductDTO currentProduct = getProductById(productId);

        // Crear DTO de actualización solo con el stock
        ProductUpdateDTO updateDTO = new ProductUpdateDTO();
        updateDTO.setStock(newStock);

        // Actualizar
        ProductDTO updatedProduct = updateProduct(productId, updateDTO);

        log.info("Stock actualizado. Producto ID: {}, Stock anterior: {}, Stock nuevo: {}",
                productId, currentProduct.getStock(), newStock);

        return updatedProduct;
    }

    /**
     * Reducir stock de un producto (para ventas)
     */
    @Override
    public ProductDTO reduceProductStock(Long productId, Integer quantity) {
        log.info("Reduciendo stock del producto ID: {} en {} unidades", productId, quantity);

        if (quantity <= 0) {
            throw new IllegalArgumentException("La cantidad a reducir debe ser mayor a cero");
        }

        // Buscar producto actual
        ProductDTO currentProduct = getProductById(productId);

        // Validar stock suficiente
        if (currentProduct.getStock() < quantity) {
            throw new IllegalArgumentException(
                    String.format("Stock insuficiente. Disponible: %d, Solicitado: %d",
                            currentProduct.getStock(), quantity)
            );
        }

        // Calcular nuevo stock
        Integer newStock = currentProduct.getStock() - quantity;

        return updateProductStock(productId, newStock);
    }

    /**
     * Aumentar stock de un producto (para reposiciones)
     */
    @Override
    public ProductDTO increaseProductStock(Long productId, Integer quantity) {
        log.info("Aumentando stock del producto ID: {} en {} unidades", productId, quantity);

        if (quantity <= 0) {
            throw new IllegalArgumentException("La cantidad a agregar debe ser mayor a cero");
        }

        // Buscar producto actual
        ProductDTO currentProduct = getProductById(productId);

        // Calcular nuevo stock
        Integer newStock = currentProduct.getStock() + quantity;

        return updateProductStock(productId, newStock);
    }

    /**
     * Obtener total de productos
     */
    @Override
    @Transactional(readOnly = true)
    public long getTotalProductsCount() {
        return productDAO.count();
    }

    /**
     * Obtener conteo de productos por vendedor
     */
    @Override
    @Transactional(readOnly = true)
    public long getProductCountBySeller(Long sellerId) {
        // Validar que el vendedor existe
        sellerService.getSellerById(sellerId);
        return productDAO.countBySellerId(sellerId);
    }

    /**
     * MÉTODO PRIVADO: Validar datos de creación de producto
     */
    private void validateProductCreateData(ProductCreateDTO createDTO) {
        if (createDTO.getName() == null || createDTO.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio");
        }

        if (createDTO.getPrice() == null || createDTO.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a cero");
        }

        if (createDTO.getStock() == null || createDTO.getStock() < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }

        if (createDTO.getSellerId() == null) {
            throw new IllegalArgumentException("El vendedor es obligatorio");
        }

        // Validar longitud del nombre
        if (createDTO.getName().length() > 100) {
            throw new IllegalArgumentException("El nombre no puede exceder 100 caracteres");
        }

        // Validar precio máximo (ejemplo de regla de negocio)
        if (createDTO.getPrice().compareTo(new BigDecimal("99999999.99")) > 0) {
            throw new IllegalArgumentException("El precio excede el máximo permitido");
        }
    }

    /**
     * MÉTODO PRIVADO: Validar datos de actualización de producto
     */
    private void validateProductUpdateData(ProductUpdateDTO updateDTO) {
        if (updateDTO.getName() != null && updateDTO.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }

        if (updateDTO.getName() != null && updateDTO.getName().length() > 100) {
            throw new IllegalArgumentException("El nombre no puede exceder 100 caracteres");
        }

        if (updateDTO.getPrice() != null && updateDTO.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a cero");
        }

        if (updateDTO.getStock() != null && updateDTO.getStock() < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }

        if (updateDTO.getPrice() != null && updateDTO.getPrice().compareTo(new BigDecimal("99999999.99")) > 0) {
            throw new IllegalArgumentException("El precio excede el máximo permitido");
        }
    }

    /**
     * MÉTODO PRIVADO: Validar precio
     */
    private void validatePrice(BigDecimal price) {
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El precio debe ser mayor o igual a cero");
        }
    }

    /**
     * MÉTODO PRIVADO: Validar rango de precios
     */
    private void validatePriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        validatePrice(minPrice);
        validatePrice(maxPrice);

        if (minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException("El precio mínimo no puede ser mayor al precio máximo");
        }
    }
}
