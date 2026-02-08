package com.rafaelperez.tiendaonline.businessLayer.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para ACTUALIZAR vendedores - Solo campos modificables
 * 
 * ¿POR QUÉ SEPARAR UPDATE DEL CREATE?
 * 1. SEGURIDAD: NO permite cambiar EMAIL (campo crítico/único)
 * 2. FLEXIBILIDAD: Todos los campos son OPCIONALES (actualización parcial)
 * 3. LÓGICA DE NEGOCIO: Email no se cambia para mantener trazabilidad
 * 4. SWAGGER: Documenta claramente qué se puede actualizar
 * 
 * CAMPOS EXCLUIDOS:
 * - id: No se puede cambiar (es inmutable)
 * - email: Política de negocio - no se permite cambiar
 * - createdAt/updatedAt: Los maneja el sistema
 * 
 * NOTA: Todos los campos son opcionales para permitir actualización parcial
 * USO: PUT /sellers/{id} (actualizar vendedor existente)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Datos para actualizar un vendedor existente")
public class SellerUpdateDTO {

    @Schema(description = "Nombre completo del vendedor", 
            example = "María González Tech", 
            maxLength = 100)
    private String name;

    @Schema(description = "Número de teléfono del vendedor", 
            example = "+57-300-1234567", 
            maxLength = 20)
    private String phone;

    @Schema(description = "Dirección física del vendedor", 
            example = "Carrera 15 #23-45, Bogotá, Colombia", 
            maxLength = 255)
    private String address;
}
