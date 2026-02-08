package com.rafaelperez.tiendaonline.persistenceLayer.dao;

import com.rafaelperez.tiendaonline.businessLayer.dto.SellerCreateDTO;
import com.rafaelperez.tiendaonline.businessLayer.dto.SellerDTO;
import com.rafaelperez.tiendaonline.businessLayer.dto.SellerUpdateDTO;
import com.rafaelperez.tiendaonline.persistenceLayer.entity.SellerEntity;
import com.rafaelperez.tiendaonline.persistenceLayer.mapper.SellerMapper;
import com.rafaelperez.tiendaonline.persistenceLayer.repository.SellerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * DAO para operaciones de persistencia de vendedores
 *
 * DESCRIPCION:
 * - Abstrae la lógica de acceso a datos del Service
 * - Convierte automáticamente entre Entity y DTO
 * - Centraliza las operaciones de persistencia
 * - El Service solo trabaja con DTOs, no conoce las Entity
 *
 * RESPONSABILIDADES:
 * 1. Usar Repository para acceso a BD
 * 2. Usar Mapper para convertir Entity ↔ DTO
 * 3. Manejar excepciones de persistencia
 * 4. Exponer solo DTOs al Service
 */
@Repository
@RequiredArgsConstructor
public class SellerDAO {

    private final SellerRepository sellerRepository;
    private final SellerMapper sellerMapper;

    /**
     * Crear un nuevo vendedor
     *
     * FLUJO:
     * 1. CreateDTO → Entity (con Mapper)
     * 2. Guardar Entity en BD (con Repository)
     * 3. Entity guardada → DTO (con Mapper)
     * 4. Retornar DTO al Service
     */
    public SellerDTO save(SellerCreateDTO createDTO) {
        SellerEntity entity = sellerMapper.toEntity(createDTO);
        SellerEntity savedEntity = sellerRepository.save(entity);
        return sellerMapper.toDTO(savedEntity);
    }

    /**
     * Buscar vendedor por ID
     *
     * RETORNA: Optional<SellerDTO> porque puede no existir
     * El Service decidirá qué hacer si no existe
     */
    public Optional<SellerDTO> findById(Long id) {
        return sellerRepository.findById(id)
                .map(sellerMapper::toDTO);
    }

    /**
     * Buscar todos los vendedores
     *
     * CONVERSIÓN: Lista de Entity → Lista de DTO
     */
    public List<SellerDTO> findAll() {
        List<SellerEntity> entities = sellerRepository.findAll();
        return sellerMapper.toDTOList(entities);
    }

    /**
     * Actualizar vendedor existente
     *
     * FLUJO COMPLEJO:
     * 1. Buscar entity existente por ID
     * 2. Si existe, actualizar con UpdateDTO (usando @MappingTarget)
     * 3. Guardar entity actualizada
     * 4. Convertir a DTO y retornar
     *
     * NOTA: updateEntityFromDTO modifica la entity existente,
     * no crea una nueva (por eso usamos @MappingTarget)
     */
    public Optional<SellerDTO> update(Long id, SellerUpdateDTO updateDTO) {
        return sellerRepository.findById(id)
                .map(existingEntity -> {
                    sellerMapper.updateEntityFromDTO(updateDTO, existingEntity);
                    SellerEntity updatedEntity = sellerRepository.save(existingEntity);
                    return sellerMapper.toDTO(updatedEntity);
                });
    }

    /**
     * Eliminar vendedor por ID
     *
     * RETORNA: boolean indicando si se eliminó
     * - true: Se eliminó exitosamente
     * - false: No existía el vendedor
     */
    public boolean deleteById(Long id) {
        if (sellerRepository.existsById(id)) {
            sellerRepository.deleteById(id);
            return true;
        }
        return false;
    }

    /**
     * Verificar si existe un vendedor con ese email
     *
     * CASO DE USO: Validar email único antes de crear/actualizar
     */
    public boolean existsByEmail(String email) {
        return sellerRepository.existsByEmail(email);
    }

    /**
     * Buscar vendedor por email
     *
     * CASO DE USO: Login, búsqueda por email
     */
    public Optional<SellerDTO> findByEmail(String email) {
        return sellerRepository.findByEmail(email)
                .map(sellerMapper::toDTO);
    }

    /**
     * Buscar vendedores por nombre (contiene texto)
     *
     * CASO DE USO: Búsqueda/filtro por nombre
     */
    public List<SellerDTO> findByNameContaining(String name) {
        List<SellerEntity> entities = sellerRepository.findByNameContainingIgnoreCase(name);
        return sellerMapper.toDTOList(entities);
    }

    /**
     * Buscar vendedores que tienen productos
     *
     * CASO DE USO: Reportes, estadísticas
     */
    public List<SellerDTO> findSellersWithProducts() {
        List<SellerEntity> entities = sellerRepository.findSellersWithProducts();
        return sellerMapper.toDTOList(entities);
    }

    /**
     * Buscar vendedores sin productos
     *
     * CASO DE USO: Identificar vendedores inactivos
     */
    public List<SellerDTO> findSellersWithoutProducts() {
        List<SellerEntity> entities = sellerRepository.findSellersWithoutProducts();
        return sellerMapper.toDTOList(entities);
    }

    /**
     * Contar productos de un vendedor
     *
     * CASO DE USO: Estadísticas, validaciones de negocio
     */
    public Long countProductsBySellerId(Long sellerId) {
        return sellerRepository.countProductsBySellerId(sellerId);
    }

    /**
     * Contar total de vendedores
     *
     * CASO DE USO: Dashboard, reportes
     */
    public long count() {
        return sellerRepository.count();
    }
}
