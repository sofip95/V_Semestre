package com.rafaelperez.tiendaonline.businessLayer.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para CREAR vendedores - Solo campos que el usuario puede proporcionar
 * 
 * ¿POR QUÉ SEPARAR CREATE DEL DTO COMPLETO?
 * 1. SEGURIDAD: El cliente NO puede enviar ID (lo genera la BD)
 * 2. CLARIDAD: Solo campos que realmente necesita proporcionar
 * 3. VALIDACIÓN: Todos los campos son obligatorios para crear
 * 4. SWAGGER: Documentación clara de qué enviar en POST
 * 
 * CAMPOS EXCLUIDOS:
 * - id: Lo genera automáticamente la base de datos
 * - createdAt/updatedAt: Los maneja automáticamente el sistema
 * 
 * USO: POST /sellers (crear nuevo vendedor)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Datos para crear un nuevo vendedor")
public class SellerCreateDTO {

    @Schema(description = "Nombre completo del vendedor", 
            example = "María González Tech", 
            required = true, 
            maxLength = 100)
    private String name;

    @Schema(description = "Correo electrónico del vendedor", 
            example = "maria.gonzalez@techstore.com", 
            required = true, 
            maxLength = 150)
    private String email;

    @Schema(description = "Número de teléfono del vendedor", 
            example = "+57-300-1234567", 
            maxLength = 20)
    private String phone;

    @Schema(description = "Dirección física del vendedor", 
            example = "Carrera 15 #23-45, Bogotá, Colombia", 
            maxLength = 255)
    private String address;
}
