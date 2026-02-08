package com.rafaelperez.tiendaonline.persistenceLayer.repository;

import com.rafaelperez.tiendaonline.persistenceLayer.entity.SellerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para operaciones de base de datos con vendedores
 */
@Repository
public interface SellerRepository extends JpaRepository<SellerEntity, Long> {

    /**
     * Buscar vendedor por email
     */
    Optional<SellerEntity> findByEmail(String email);

    /**
     * Buscar vendedores por nombre (contiene texto)
     */
    List<SellerEntity> findByNameContainingIgnoreCase(String name);

    /**
     * Buscar vendedores por teléfono
     */
    Optional<SellerEntity> findByPhone(String phone);

    /**
     * Verificar si existe un vendedor con el email
     */
    boolean existsByEmail(String email);

    /**
     * Buscar vendedores que tienen productos
     */
    @Query("SELECT s FROM SellerEntity s WHERE SIZE(s.products) > 0")
    List<SellerEntity> findSellersWithProducts();

    /**
     * Buscar vendedores sin productos
     */
    @Query("SELECT s FROM SellerEntity s WHERE SIZE(s.products) = 0")
    List<SellerEntity> findSellersWithoutProducts();

    /**
     * Contar productos por vendedor
     */
    @Query("SELECT COUNT(p) FROM ProductEntity p WHERE p.sellerEntity.id = :sellerId")
    Long countProductsBySellerId(@Param("sellerId") Long sellerId);
}
