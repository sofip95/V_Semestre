package com.rafaelperez.tiendaonline.businessLayer.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO para CREAR productos - Solo campos que el usuario debe proporcionar
 * 
 * ¿POR QUÉ SEPARAR CREATE DEL DTO COMPLETO?
 * 1. SEGURIDAD: Cliente NO puede enviar ID (lo genera la BD)
 * 2. SIMPLICIDAD: Solo lo esencial para crear el producto
 * 3. VALIDACIÓN: Todos los campos obligatorios claramente definidos
 * 4. REFERENCIA: Solo sellerId (no toda la info del vendedor)
 * 
 * CAMPOS INCLUIDOS:
 * - sellerId: Referencia al vendedor (debe existir)
 * - Datos básicos del producto que el usuario proporciona
 * 
 * CAMPOS EXCLUIDOS:
 * - id: Lo genera la base de datos
 * - sellerName/sellerEmail: Se obtienen automáticamente del sellerId
 * - createdAt/updatedAt: Los maneja el sistema
 * 
 * USO: POST /products (crear nuevo producto)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Datos para crear un nuevo producto")
public class ProductCreateDTO {

    @Schema(description = "Nombre del producto", 
            example = "Laptop ASUS VivoBook 15", 
            required = true, 
            maxLength = 100)
    private String name;

    @Schema(description = "Descripción detallada del producto", 
            example = "Laptop con procesador Intel Core i5, 8GB RAM, 256GB SSD, pantalla 15.6 pulgadas")
    private String description;

    @Schema(description = "Precio del producto en pesos colombianos", 
            example = "2150000.00", 
            required = true, 
            minimum = "0.01")
    private BigDecimal price;

    @Schema(description = "Cantidad disponible en inventario", 
            example = "15", 
            required = true, 
            minimum = "0")
    private Integer stock;

    @Schema(description = "ID del vendedor que ofrece el producto", 
            example = "1", 
            required = true)
    private Long sellerId;
}
