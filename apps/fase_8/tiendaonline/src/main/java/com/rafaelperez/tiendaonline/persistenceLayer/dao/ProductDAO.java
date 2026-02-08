package com.rafaelperez.tiendaonline.persistenceLayer.dao;

import com.rafaelperez.tiendaonline.businessLayer.dto.ProductCreateDTO;
import com.rafaelperez.tiendaonline.businessLayer.dto.ProductDTO;
import com.rafaelperez.tiendaonline.businessLayer.dto.ProductUpdateDTO;
import com.rafaelperez.tiendaonline.persistenceLayer.entity.ProductEntity;
import com.rafaelperez.tiendaonline.persistenceLayer.mapper.ProductMapper;
import com.rafaelperez.tiendaonline.persistenceLayer.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * DAO para operaciones de persistencia de productos
 *
 * DESCRIPCION:
 * - Productos tienen relación con vendedores
 * - Necesita validar que el vendedor existe al crear producto
 * - Incluye consultas con filtros (precio, stock, vendedor)
 * - Maneja información denormalizada (sellerName, sellerEmail)
 */
@Repository
@RequiredArgsConstructor
public class ProductDAO {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    /**
     * Crear un nuevo producto
     *
     * FLUJO:
     * 1. CreateDTO → Entity (Mapper convierte sellerId → SellerEntity)
     * 2. Guardar Entity en BD
     * 3. Entity guardada → DTO (con información del vendedor)
     *
     * NOTA: El Mapper maneja la conversión sellerId → SellerEntity automáticamente
     */
    public ProductDTO save(ProductCreateDTO createDTO) {
        ProductEntity entity = productMapper.toEntity(createDTO);
        ProductEntity savedEntity = productRepository.save(entity);
        return productMapper.toDTO(savedEntity);
    }

    /**
     * Buscar producto por ID
     *
     * INCLUYE: Información denormalizada del vendedor (sellerName, sellerEmail)
     */
    public Optional<ProductDTO> findById(Long id) {
        return productRepository.findById(id)
                .map(productMapper::toDTO);
    }

    /**
     * Buscar todos los productos
     *
     * PERFORMANCE: Puede incluir muchos productos, considerar paginación en Service
     */
    public List<ProductDTO> findAll() {
        List<ProductEntity> entities = productRepository.findAll();
        return productMapper.toDTOList(entities);
    }

    /**
     * Actualizar producto existente
     *
     * RESTRICCIÓN: NO se puede cambiar de vendedor (por política de negocio)
     * El ProductMapper ignora sellerId en actualizaciones
     */
    public Optional<ProductDTO> update(Long id, ProductUpdateDTO updateDTO) {
        return productRepository.findById(id)
                .map(existingEntity -> {
                    productMapper.updateEntityFromDTO(updateDTO, existingEntity);
                    ProductEntity updatedEntity = productRepository.save(existingEntity);
                    return productMapper.toDTO(updatedEntity);
                });
    }

    /**
     * Eliminar producto por ID
     */
    public boolean deleteById(Long id) {
        if (productRepository.existsById(id)) {
            productRepository.deleteById(id);
            return true;
        }
        return false;
    }

    /**
     * Buscar productos por vendedor
     *
     * CASO DE USO: Ver todos los productos de un vendedor específico
     */
    public List<ProductDTO> findBySellerEntityId(Long sellerId) {
        List<ProductEntity> entities = productRepository.findBySellerEntityId(sellerId);
        return productMapper.toDTOList(entities);
    }

    /**
     * Buscar productos por nombre (contiene texto)
     *
     * CASO DE USO: Búsqueda de productos, autocomplete
     */
    public List<ProductDTO> findByNameContaining(String name) {
        List<ProductEntity> entities = productRepository.findByNameContainingIgnoreCase(name);
        return productMapper.toDTOList(entities);
    }

    /**
     * Buscar productos con stock disponible
     *
     * CASO DE USO: Mostrar solo productos que se pueden vender
     */
    public List<ProductDTO> findAvailableProducts() {
        List<ProductEntity> entities = productRepository.findByStockGreaterThan(0);
        return productMapper.toDTOList(entities);
    }

    /**
     * Buscar productos sin stock
     *
     * CASO DE USO: Reportes de productos agotados
     */
    public List<ProductDTO> findOutOfStockProducts() {
        List<ProductEntity> entities = productRepository.findByStock(0);
        return productMapper.toDTOList(entities);
    }

    /**
     * Buscar productos en rango de precios
     *
     * CASO DE USO: Filtros de precio en búsquedas
     */
    public List<ProductDTO> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        List<ProductEntity> entities = productRepository.findByPriceBetween(minPrice, maxPrice);
        return productMapper.toDTOList(entities);
    }

    /**
     * Buscar productos más baratos que un precio
     *
     * CASO DE USO: Filtro "menos de $X"
     */
    public List<ProductDTO> findByPriceLessThan(BigDecimal price) {
        List<ProductEntity> entities = productRepository.findByPriceLessThan(price);
        return productMapper.toDTOList(entities);
    }

    /**
     * Buscar productos más caros que un precio
     *
     * CASO DE USO: Filtro "más de $X"
     */
    public List<ProductDTO> findByPriceGreaterThan(BigDecimal price) {
        List<ProductEntity> entities = productRepository.findByPriceGreaterThan(price);
        return productMapper.toDTOList(entities);
    }

    /**
     * Buscar productos de un vendedor con stock
     *
     * CASO DE USO: Productos disponibles de un vendedor específico
     */
    public List<ProductDTO> findBySellerIdAndWithStock(Long sellerId) {
        List<ProductEntity> entities = productRepository.findBySellerEntityIdAndStockGreaterThan(sellerId, 0);
        return productMapper.toDTOList(entities);
    }

    /**
     * Buscar productos ordenados por precio (ascendente)
     *
     * CASO DE USO: Orden "menor a mayor precio"
     */
    public List<ProductDTO> findAllOrderByPriceAsc() {
        List<ProductEntity> entities = productRepository.findAllByOrderByPriceAsc();
        return productMapper.toDTOList(entities);
    }

    /**
     * Buscar productos ordenados por precio (descendente)
     *
     * CASO DE USO: Orden "mayor a menor precio"
     */
    public List<ProductDTO> findAllOrderByPriceDesc() {
        List<ProductEntity> entities = productRepository.findAllByOrderByPriceDesc();
        return productMapper.toDTOList(entities);
    }

    /**
     * Buscar productos más recientes
     *
     * CASO DE USO: "Productos nuevos", timeline
     */
    public List<ProductDTO> findLatestProducts() {
        List<ProductEntity> entities = productRepository.findAllByOrderByCreatedAtDesc();
        return productMapper.toDTOList(entities);
    }

    /**
     * Buscar productos disponibles ordenados por precio
     *
     * CASO DE USO: Catálogo ordenado solo con productos vendibles
     */
    public List<ProductDTO> findAvailableProductsOrderByPrice() {
        List<ProductEntity> entities = productRepository.findAvailableProductsOrderByPrice();
        return productMapper.toDTOList(entities);
    }

    /**
     * Buscar productos de un vendedor ordenados por precio
     *
     * CASO DE USO: Catálogo del vendedor ordenado
     */
    public List<ProductDTO> findBySellerIdOrderByPrice(Long sellerId) {
        List<ProductEntity> entities = productRepository.findBySellerIdOrderByPrice(sellerId);
        return productMapper.toDTOList(entities);
    }

    /**
     * Calcular valor total del inventario por vendedor
     *
     * CASO DE USO: Reportes financieros, estadísticas del vendedor
     * RETORNA: null si el vendedor no existe o no tiene productos
     */
    public BigDecimal calculateInventoryValueBySeller(Long sellerId) {
        return productRepository.calculateInventoryValueBySeller(sellerId);
    }

    /**
     * Buscar productos con stock bajo
     *
     * CASO DE USO: Alertas de inventario, reposición
     */
    public List<ProductDTO> findLowStockProducts() {
        List<ProductEntity> entities = productRepository.findLowStockProducts();
        return productMapper.toDTOList(entities);
    }

    /**
     * Contar total de productos
     *
     * CASO DE USO: Dashboard, estadísticas generales
     */
    public long count() {
        return productRepository.count();
    }

    /**
     * Contar productos por vendedor
     *
     * CASO DE USO: Estadísticas del vendedor
     */
    public long countBySellerId(Long sellerId) {
        return productRepository.findBySellerEntityId(sellerId).size();
    }
}
