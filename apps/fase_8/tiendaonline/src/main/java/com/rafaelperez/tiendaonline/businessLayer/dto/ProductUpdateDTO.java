package com.rafaelperez.tiendaonline.businessLayer.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO para ACTUALIZAR productos - Solo campos modificables
 * 
 * ¿POR QUÉ SEPARAR UPDATE DEL CREATE?
 * 1. FLEXIBILIDAD: Todos los campos son OPCIONALES (actualización parcial)
 * 2. LÓGICA DE NEGOCIO: NO permite cambiar vendedor (sellerId) después de crear
 * 3. SEGURIDAD: Evita reasignaciones no autorizadas de productos
 * 4. SWAGGER: Documenta claramente qué se puede modificar
 * 
 * CAMPOS INCLUIDOS:
 * - Solo los datos del producto que se pueden cambiar
 * - Todos opcionales para permitir PATCH (actualización parcial)
 * 
 * CAMPOS EXCLUIDOS:
 * - id: No se puede cambiar (inmutable)
 * - sellerId: Política de negocio - un producto no cambia de vendedor
 * - sellerName/sellerEmail: Campos derivados, no se actualizan directamente
 * - createdAt/updatedAt: Los maneja el sistema
 * 
 * USO: PUT/PATCH /products/{id} (actualizar producto existente)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Datos para actualizar un producto existente")
public class ProductUpdateDTO {

    @Schema(description = "Nombre del producto", 
            example = "Laptop ASUS VivoBook 15", 
            maxLength = 100)
    private String name;

    @Schema(description = "Descripción detallada del producto", 
            example = "Laptop con procesador Intel Core i5, 8GB RAM, 256GB SSD, pantalla 15.6 pulgadas")
    private String description;

    @Schema(description = "Precio del producto en pesos colombianos", 
            example = "2150000.00", 
            minimum = "0.01")
    private BigDecimal price;

    @Schema(description = "Cantidad disponible en inventario", 
            example = "15", 
            minimum = "0")
    private Integer stock;
}
