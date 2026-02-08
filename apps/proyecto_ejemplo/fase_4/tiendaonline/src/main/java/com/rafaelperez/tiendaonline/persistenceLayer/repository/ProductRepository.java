package com.rafaelperez.tiendaonline.persistenceLayer.repository;

import com.rafaelperez.tiendaonline.persistenceLayer.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Repositorio para operaciones de base de datos con productos
 */
@Repository
public interface ProductRepository extends JpaRepository<ProductEntity, Long> {

    /**
     * Buscar productos por vendedor
     */
    List<ProductEntity> findBySellerEntityId(Long sellerId);

    /**
     * Buscar productos por nombre (contiene texto)
     */
    List<ProductEntity> findByNameContainingIgnoreCase(String name);

    /**
     * Buscar productos con stock disponible
     */
    List<ProductEntity> findByStockGreaterThan(Integer stock);

    /**
     * Buscar productos sin stock
     */
    List<ProductEntity> findByStock(Integer stock);

    /**
     * Buscar productos en rango de precios
     */
    List<ProductEntity> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);

    /**
     * Buscar productos más baratos que un precio
     */
    List<ProductEntity> findByPriceLessThan(BigDecimal price);

    /**
     * Buscar productos más caros que un precio
     */
    List<ProductEntity> findByPriceGreaterThan(BigDecimal price);

    /**
     * Buscar productos de un vendedor con stock
     */
    List<ProductEntity> findBySellerEntityIdAndStockGreaterThan(Long sellerId, Integer stock);

    /**
     * Buscar productos ordenados por precio ascendente
     */
    List<ProductEntity> findAllByOrderByPriceAsc();

    /**
     * Buscar productos ordenados por precio descendente
     */
    List<ProductEntity> findAllByOrderByPriceDesc();

    /**
     * Buscar productos ordenados por stock descendente
     */
    List<ProductEntity> findAllByOrderByStockDesc();

    /**
     * Buscar productos más recientes
     */
    List<ProductEntity> findAllByOrderByCreatedAtDesc();

    /**
     * Productos con stock disponible ordenados por precio
     */
    @Query("SELECT p FROM ProductEntity p WHERE p.stock > 0 ORDER BY p.price ASC")
    List<ProductEntity> findAvailableProductsOrderByPrice();

    /**
     * Buscar productos por vendedor ordenados por precio
     */
    @Query("SELECT p FROM ProductEntity p WHERE p.sellerEntity.id = :sellerId ORDER BY p.price ASC")
    List<ProductEntity> findBySellerIdOrderByPrice(@Param("sellerId") Long sellerId);

    /**
     * Calcular valor total del inventario por vendedor
     */
    @Query("SELECT SUM(p.price * p.stock) FROM ProductEntity p WHERE p.sellerEntity.id = :sellerId")
    BigDecimal calculateInventoryValueBySeller(@Param("sellerId") Long sellerId);

    /**
     * Productos más vendidos (mayor stock inicial - stock actual, simulado)
     */
    @Query("SELECT p FROM ProductEntity p WHERE p.stock < 10 ORDER BY p.stock ASC")
    List<ProductEntity> findLowStockProducts();
}