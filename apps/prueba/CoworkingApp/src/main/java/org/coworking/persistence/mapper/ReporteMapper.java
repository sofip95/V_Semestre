package org.coworking.persistence.mapper;

import org.coworking.domain.dto.ReporteDTO;
import org.coworking.persistence.entity.ReporteEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Mapper para conversión entre ReporteDTO y ReporteEntity
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface ReporteMapper {

    /**
     * Convierte ReporteEntity a ReporteDTO
     */
    ReporteDTO toDTO(ReporteEntity entity);

    /**
     * Convierte ReporteDTO a ReporteEntity
     */
    ReporteEntity toEntity(ReporteDTO dto);

    /**
     * Convierte lista de ReporteEntity a lista de ReporteDTO
     */
    List<ReporteDTO> toDTOList(List<ReporteEntity> entities);

    /**
     * Actualiza una entidad existente con los datos del DTO
     */
    @Mapping(target = "id", ignore = true)
    void updateEntityFromDTO(ReporteDTO dto, @MappingTarget ReporteEntity entity);
}
