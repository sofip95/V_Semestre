package org.coworking.persistence.mapper;

import org.coworking.domain.dto.RecursoDTO;
import org.coworking.persistence.entity.RecursoEntity;
import org.mapstruct.*;

import java.util.List;

/**
 * Mapper para Recurso
 */
@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface RecursoMapper {

    /**
     * Convierte Entity a DTO
     */
    @Mapping(target = "disponible", expression = "java(\"DISPONIBLE\".equals(entity.getEstado()))")
    RecursoDTO toDTO(RecursoEntity entity);

    /**
     * Convierte lista de Entity a lista de DTO
     */
    List<RecursoDTO> toDTOList(List<RecursoEntity> entities);

    /**
     * Convierte DTO a Entity
     */
    @Mapping(target = "estado", expression = "java(dto.getDisponible() != null && dto.getDisponible() ? \"DISPONIBLE\" : \"OCUPADO\")")
    RecursoEntity toEntity(RecursoDTO dto);

    /**
     * Actualiza Entity desde DTO
     */
    @Mapping(target = "estado", expression = "java(dto.getDisponible() != null && dto.getDisponible() ? \"DISPONIBLE\" : \"OCUPADO\")")
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDTO(RecursoDTO dto, @MappingTarget RecursoEntity entity);
}
