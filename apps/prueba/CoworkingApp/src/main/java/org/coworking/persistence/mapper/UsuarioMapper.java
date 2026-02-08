package org.coworking.persistence.mapper;

import org.coworking.domain.dto.UsuarioDTO;
import org.coworking.persistence.entity.UsuarioEntity;
import org.mapstruct.*;

import java.util.List;

/**
 * Mapper para conversiones entre UsuarioEntity y UsuarioDTO usando MapStruct.
 */
@Mapper(
        componentModel = "spring",
        uses = {SuscripcionMapper.class}, // Usará SuscripcionMapper solo al convertir Entity -> DTO
        unmappedTargetPolicy = ReportingPolicy.WARN
)
public interface UsuarioMapper {

    /**
     * Entity -> DTO (para lecturas y respuestas)
     * Incluye la suscripción si existe.
     */
    @Mapping(target = "suscripcion", source = "suscripcion")
    UsuarioDTO toDTO(UsuarioEntity entity);

    /**
     * Lista de Entities -> Lista de DTOs
     */
    List<UsuarioDTO> toDTOList(List<UsuarioEntity> entities);

    /**
     * DTO -> Entity (para creación)
     * No mapea la suscripción porque se asigna después.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "suscripcion", ignore = true)
    UsuarioEntity toEntity(UsuarioDTO dto);

    /**
     * Actualiza un Entity existente con datos del DTO (sin sobrescribir nulos ni tocar la suscripción)
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "suscripcion", ignore = true)
    void updateEntityFromDTO(UsuarioDTO dto, @MappingTarget UsuarioEntity entity);
}
