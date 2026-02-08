package org.coworking.persistence.mapper;

import org.coworking.domain.dto.SuscripcionDTO;
import org.coworking.persistence.entity.SuscripcionEntity;
import org.coworking.persistence.entity.UsuarioEntity;
import org.mapstruct.*;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, unmappedSourcePolicy = ReportingPolicy.IGNORE, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface SuscripcionMapper {

    @Mapping(target = "usuario", source = "usuarioId", qualifiedByName = "usuarioIdToEntity")
    @Mapping(target = "nombrePlan", source = "tipo")
    @Mapping(target = "descripcion", ignore = true)
    @Mapping(target = "precioMensual", source = "precioMensual")
    @Mapping(target = "duracionMeses", source = "horasIncluidas")
    @Mapping(target = "estado", source = "estado")
    @Mapping(target = "fechaInicio", source = "fechaInicio")
    @Mapping(target = "fechaFin", source = "fechaFin")
    @Mapping(target = "fechaCreacion", source = "createdAt")
    SuscripcionEntity toEntity(SuscripcionDTO dto);

    @Mapping(target = "usuarioId", source = "usuario.id")
    @Mapping(target = "tipo", source = "nombrePlan")
    @Mapping(target = "estado", source = "estado")
    @Mapping(target = "precioMensual", source = "precioMensual")
    @Mapping(target = "horasIncluidas", source = "duracionMeses")
    @Mapping(target = "fechaInicio", source = "fechaInicio")
    @Mapping(target = "fechaFin", source = "fechaFin")
    @Mapping(target = "renovacionAutomatica", ignore = true)
    @Mapping(target = "metodoPagoPreferido", ignore = true)
    @Mapping(target = "createdAt", source = "fechaCreacion")
    @Mapping(target = "updatedAt", ignore = true)
    SuscripcionDTO toDTO(SuscripcionEntity entity);

    /**
     * Convierte lista de SuscripcionEntity a lista de SuscripcionDTO
     */
    List<SuscripcionDTO> toDTOList(List<SuscripcionEntity> entities);

    /**
     * Actualiza Entity desde DTO
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "usuario", source = "usuarioId", qualifiedByName = "usuarioIdToEntity")
    @Mapping(target = "nombrePlan", source = "tipo")
    @Mapping(target = "descripcion", ignore = true)
    @Mapping(target = "precioMensual", source = "precioMensual")
    @Mapping(target = "duracionMeses", source = "horasIncluidas")
    @Mapping(target = "estado", source = "estado")
    @Mapping(target = "fechaInicio", source = "fechaInicio")
    @Mapping(target = "fechaFin", source = "fechaFin")
    @Mapping(target = "fechaCreacion", source = "createdAt")
    SuscripcionEntity updateEntityFromDTO(SuscripcionDTO dto, @MappingTarget SuscripcionEntity entity);

    @Named("usuarioIdToEntity")
    default UsuarioEntity usuarioIdToEntity(Long usuarioId) {
        if (usuarioId == null) {
            return null;
        }
        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setId(usuarioId);
        return usuario;
    }
}
