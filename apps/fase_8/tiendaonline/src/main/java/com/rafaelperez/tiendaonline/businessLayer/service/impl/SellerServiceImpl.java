package com.rafaelperez.tiendaonline.businessLayer.service.impl;

import com.rafaelperez.tiendaonline.businessLayer.dto.SellerCreateDTO;
import com.rafaelperez.tiendaonline.businessLayer.dto.SellerDTO;
import com.rafaelperez.tiendaonline.businessLayer.dto.SellerUpdateDTO;
import com.rafaelperez.tiendaonline.businessLayer.service.SellerService;
import com.rafaelperez.tiendaonline.persistenceLayer.dao.SellerDAO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementación del servicio de vendedores
 *
 * ANOTACIONES:
 * @Service - Marca como componente de servicio de Spring
 * @Transactional - Manejo automático de transacciones
 * @RequiredArgsConstructor - Lombok genera constructor con dependencias final
 * @Slf4j - Lombok genera logger automáticamente
 *
 * PRINCIPIOS APLICADOS:
 * - Inversión de Dependencias: Depende de SellerDAO (abstracción)
 * - Single Responsibility: Solo lógica de negocio de vendedores
 * - Fail Fast: Validaciones tempranas y excepciones claras
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class SellerServiceImpl implements SellerService {

    private final SellerDAO sellerDAO;

    /**
     * Crear un nuevo vendedor con validaciones de negocio
     */
    @Override
    public SellerDTO createSeller(SellerCreateDTO createDTO) {
        log.info("Creando nuevo vendedor con email: {}", createDTO.getEmail());

        // Validación de negocio: Email único
        if (sellerDAO.existsByEmail(createDTO.getEmail())) {
            log.warn("Intento de crear vendedor con email duplicado: {}", createDTO.getEmail());
            throw new IllegalArgumentException("Ya existe un vendedor con el email: " + createDTO.getEmail());
        }

        // Validaciones adicionales de negocio
        validateSellerCreateData(createDTO);

        // Crear vendedor
        SellerDTO createdSeller = sellerDAO.save(createDTO);
        log.info("Vendedor creado exitosamente con ID: {}", createdSeller.getId());

        return createdSeller;
    }

    /**
     * Buscar vendedor por ID con manejo de errores
     */
    @Override
    @Transactional(readOnly = true)
    public SellerDTO getSellerById(Long id) {
        log.debug("Buscando vendedor por ID: {}", id);

        return sellerDAO.findById(id)
                .orElseThrow(() -> {
                    log.warn("Vendedor no encontrado con ID: {}", id);
                    return new RuntimeException("Vendedor no encontrado con ID: " + id);
                });
    }

    /**
     * Obtener todos los vendedores
     */
    @Override
    @Transactional(readOnly = true)
    public List<SellerDTO> getAllSellers() {
        log.debug("Obteniendo todos los vendedores");
        return sellerDAO.findAll();
    }

    /**
     * Actualizar vendedor con validaciones
     */
    @Override
    public SellerDTO updateSeller(Long id, SellerUpdateDTO updateDTO) {
        log.info("Actualizando vendedor ID: {}", id);

        // Verificar que el vendedor existe
        if (!sellerDAO.findById(id).isPresent()) {
            log.warn("Intento de actualizar vendedor inexistente ID: {}", id);
            throw new RuntimeException("Vendedor no encontrado con ID: " + id);
        }

        // Validaciones de negocio
        validateSellerUpdateData(updateDTO);

        // Actualizar
        SellerDTO updatedSeller = sellerDAO.update(id, updateDTO)
                .orElseThrow(() -> new RuntimeException("Error al actualizar vendedor"));

        log.info("Vendedor actualizado exitosamente ID: {}", id);
        return updatedSeller;
    }

    /**
     * Eliminar vendedor con validaciones de negocio
     */
    @Override
    public void deleteSeller(Long id) {
        log.info("Eliminando vendedor ID: {}", id);

        // Verificar que el vendedor existe
        SellerDTO seller = getSellerById(id);

        // Regla de negocio: No eliminar si tiene productos
        Long productCount = sellerDAO.countProductsBySellerId(id);
        if (productCount > 0) {
            log.warn("Intento de eliminar vendedor con productos. ID: {}, Productos: {}", id, productCount);
            throw new IllegalStateException(
                    String.format("No se puede eliminar el vendedor porque tiene %d producto(s) asociado(s)", productCount)
            );
        }

        // Eliminar vendedor
        boolean deleted = sellerDAO.deleteById(id);
        if (!deleted) {
            throw new RuntimeException("Error al eliminar vendedor con ID: " + id);
        }

        log.info("Vendedor eliminado exitosamente ID: {}", id);
    }

    /**
     * Buscar vendedor por email
     */
    @Override
    @Transactional(readOnly = true)
    public SellerDTO getSellerByEmail(String email) {
        log.debug("Buscando vendedor por email: {}", email);

        return sellerDAO.findByEmail(email)
                .orElseThrow(() -> {
                    log.warn("Vendedor no encontrado con email: {}", email);
                    return new RuntimeException("Vendedor no encontrado con email: " + email);
                });
    }

    /**
     * Buscar vendedores por nombre
     */
    @Override
    @Transactional(readOnly = true)
    public List<SellerDTO> searchSellersByName(String name) {
        log.debug("Buscando vendedores por nombre: {}", name);

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de búsqueda no puede estar vacío");
        }

        return sellerDAO.findByNameContaining(name);
    }

    /**
     * Obtener vendedores activos (con productos)
     */
    @Override
    @Transactional(readOnly = true)
    public List<SellerDTO> getActiveSellers() {
        log.debug("Obteniendo vendedores activos");
        return sellerDAO.findSellersWithProducts();
    }

    /**
     * Obtener vendedores inactivos (sin productos)
     */
    @Override
    @Transactional(readOnly = true)
    public List<SellerDTO> getInactiveSellers() {
        log.debug("Obteniendo vendedores inactivos");
        return sellerDAO.findSellersWithoutProducts();
    }

    /**
     * Verificar si email está en uso
     */
    @Override
    @Transactional(readOnly = true)
    public boolean isEmailTaken(String email) {
        return sellerDAO.existsByEmail(email);
    }

    /**
     * Obtener conteo de productos del vendedor
     */
    @Override
    @Transactional(readOnly = true)
    public Long getSellerProductCount(Long sellerId) {
        // Verificar que el vendedor existe
        getSellerById(sellerId);
        return sellerDAO.countProductsBySellerId(sellerId);
    }

    /**
     * Obtener total de vendedores
     */
    @Override
    @Transactional(readOnly = true)
    public long getTotalSellersCount() {
        return sellerDAO.count();
    }

    /**
     * MÉTODO PRIVADO: Validar datos de creación
     */
    private void validateSellerCreateData(SellerCreateDTO createDTO) {
        if (createDTO.getName() == null || createDTO.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del vendedor es obligatorio");
        }

        if (createDTO.getEmail() == null || createDTO.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("El email del vendedor es obligatorio");
        }

        // Validación adicional de formato de email
        if (!isValidEmail(createDTO.getEmail())) {
            throw new IllegalArgumentException("El formato del email no es válido");
        }

        // Validar longitud del nombre
        if (createDTO.getName().length() > 100) {
            throw new IllegalArgumentException("El nombre no puede exceder 100 caracteres");
        }
    }

    /**
     * MÉTODO PRIVADO: Validar datos de actualización
     */
    private void validateSellerUpdateData(SellerUpdateDTO updateDTO) {
        if (updateDTO.getName() != null && updateDTO.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }

        if (updateDTO.getName() != null && updateDTO.getName().length() > 100) {
            throw new IllegalArgumentException("El nombre no puede exceder 100 caracteres");
        }
    }

    /**
     * MÉTODO PRIVADO: Validar formato de email básico
     */
    private boolean isValidEmail(String email) {
        // Validación básica de email
        return email.contains("@") && email.contains(".");
    }
}
