package com.rafaelperez.tiendaonline.businessLayer.service;

import com.rafaelperez.tiendaonline.businessLayer.dto.SellerCreateDTO;
import com.rafaelperez.tiendaonline.businessLayer.dto.SellerDTO;
import com.rafaelperez.tiendaonline.businessLayer.dto.SellerUpdateDTO;

import java.util.List;

/**
 * Interfaz del servicio de vendedores
 *
 * DESCRIPCION:
 * - Principio de Inversión de Dependencias (SOLID)
 * - Facilita testing (se puede mockear fácilmente)
 * - Permite múltiples implementaciones si es necesario
 * - El Controller depende de la interfaz, no de la implementación
 *
 * RESPONSABILIDADES DEL SERVICE:
 * - Lógica de negocio
 * - Validaciones de negocio
 * - Coordinación entre diferentes DAOs si es necesario
 * - Manejo de transacciones
 * - Transformaciones de datos específicas del negocio
 */
public interface SellerService {

    /**
     * Crear un nuevo vendedor
     *
     * VALIDACIONES DE NEGOCIO:
     * - Email único
     * - Formato de datos correcto
     * - Reglas específicas del negocio
     *
     * @param createDTO Datos del vendedor a crear
     * @return DTO del vendedor creado con ID generado
     * @throws IllegalArgumentException Si los datos no son válidos
     * @throws RuntimeException Si el email ya existe
     */
    SellerDTO createSeller(SellerCreateDTO createDTO);

    /**
     * Buscar vendedor por ID
     *
     * @param id ID del vendedor
     * @return DTO del vendedor encontrado
     * @throws RuntimeException Si el vendedor no existe
     */
    SellerDTO getSellerById(Long id);

    /**
     * Buscar todos los vendedores
     *
     * @return Lista de todos los vendedores
     */
    List<SellerDTO> getAllSellers();

    /**
     * Actualizar vendedor existente
     *
     * VALIDACIONES:
     * - Vendedor debe existir
     * - Datos de actualización válidos
     * - No violar reglas de negocio
     *
     * @param id ID del vendedor a actualizar
     * @param updateDTO Datos a actualizar
     * @return DTO del vendedor actualizado
     * @throws RuntimeException Si el vendedor no existe
     */
    SellerDTO updateSeller(Long id, SellerUpdateDTO updateDTO);

    /**
     * Eliminar vendedor
     *
     * REGLAS DE NEGOCIO:
     * - Verificar si tiene productos asociados
     * - Solo permitir eliminación si no tiene productos
     * - O implementar eliminación en cascada según reglas de negocio
     *
     * @param id ID del vendedor a eliminar
     * @throws RuntimeException Si el vendedor no existe o tiene productos asociados
     */
    void deleteSeller(Long id);

    /**
     * Buscar vendedor por email
     *
     * CASO DE USO: Login, verificación de unicidad
     *
     * @param email Email del vendedor
     * @return DTO del vendedor encontrado
     * @throws RuntimeException Si no se encuentra
     */
    SellerDTO getSellerByEmail(String email);

    /**
     * Buscar vendedores por nombre (contiene texto)
     *
     * CASO DE USO: Búsqueda, filtros
     *
     * @param name Texto a buscar en el nombre
     * @return Lista de vendedores que coinciden
     */
    List<SellerDTO> searchSellersByName(String name);

    /**
     * Obtener vendedores activos (que tienen productos)
     *
     * CASO DE USO: Reportes, estadísticas
     *
     * @return Lista de vendedores con productos
     */
    List<SellerDTO> getActiveSellers();

    /**
     * Obtener vendedores inactivos (sin productos)
     *
     * CASO DE USO: Identificar vendedores a contactar
     *
     * @return Lista de vendedores sin productos
     */
    List<SellerDTO> getInactiveSellers();

    /**
     * Verificar si un email ya está en uso
     *
     * CASO DE USO: Validación antes de crear/actualizar
     *
     * @param email Email a verificar
     * @return true si ya existe, false si está disponible
     */
    boolean isEmailTaken(String email);

    /**
     * Obtener estadísticas del vendedor
     *
     * CASO DE USO: Dashboard del vendedor
     *
     * @param sellerId ID del vendedor
     * @return Número de productos del vendedor
     */
    Long getSellerProductCount(Long sellerId);

    /**
     * Obtener total de vendedores en el sistema
     *
     * CASO DE USO: Dashboard administrativo
     *
     * @return Número total de vendedores
     */
    long getTotalSellersCount();
}
