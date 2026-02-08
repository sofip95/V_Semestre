package org.coworking.persistence.mapper;

import org.coworking.domain.dto.ReservaDTO;
import org.coworking.persistence.entity.RecursoEntity;
import org.coworking.persistence.entity.ReservaEntity;
import org.coworking.persistence.entity.UsuarioEntity;
import org.mapstruct.*;
import org.mapstruct.ReportingPolicy;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Mapper para conversiones entre ReservaEntity y ReservaDTO usando MapStruct
 */
@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.WARN,
        unmappedSourcePolicy = ReportingPolicy.IGNORE
)
public interface ReservaMapper {

    /**
     * Convierte ReservaEntity a ReservaDTO
     */
    @Mapping(target = "usuarioId", source = "usuarioEntity.id")
    @Mapping(target = "recursoId", source = "recursoEntity.id")
    ReservaDTO toDTO(ReservaEntity entity);

    /**
     * Convierte lista de ReservaEntity a lista de ReservaDTO
     */
    List<ReservaDTO> toDTOList(List<ReservaEntity> entities);

    /**
     * Convierte ReservaDTO a ReservaEntity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "usuarioEntity", source = "usuarioId", qualifiedByName = "createUsuarioEntityFromId")
    @Mapping(target = "recursoEntity", source = "recursoId", qualifiedByName = "createRecursoEntityFromId")
    ReservaEntity toEntity(ReservaDTO reservaDTO);

    /**
     * Actualiza ReservaEntity existente con datos de ReservaDTO
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "usuarioEntity", ignore = true)
    @Mapping(target = "recursoEntity", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDTO(ReservaDTO reservaDTO, @MappingTarget ReservaEntity entity);

    /**
     * Método auxiliar: Crea UsuarioEntity con solo el ID
     */
    @Named("createUsuarioEntityFromId")
    default UsuarioEntity createUsuarioEntityFromId(Long usuarioId) {
        if (usuarioId == null) {
            return null;
        }
        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setId(usuarioId);
        return usuario;
    }

    /**
     * Método auxiliar: Crea RecursoEntity con solo el ID
     */
    @Named("createRecursoEntityFromId")
    default RecursoEntity createRecursoEntityFromId(Long recursoId) {
        if (recursoId == null) {
            return null;
        }
        RecursoEntity recurso = new RecursoEntity();
        recurso.setId(recursoId);
        return recurso;
    }
}
