package org.coworking.persistence.mapper;

import org.coworking.domain.dto.NotificacionDTO;
import org.coworking.persistence.entity.NotificacionEntity;
import org.coworking.persistence.entity.UsuarioEntity;
import org.mapstruct.*;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, unmappedSourcePolicy = ReportingPolicy.IGNORE, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface NotificacionMapper {

    @Mapping(target = "usuario", source = "usuarioId", qualifiedByName = "usuarioIdToEntity")
    @Mapping(target = "titulo", source = "titulo")
    @Mapping(target = "mensaje", source = "mensaje")
    @Mapping(target = "tipo", source = "tipo")
    @Mapping(target = "estado", source = "leida", qualifiedByName = "booleanToEstado")
    @Mapping(target = "fechaCreacion", source = "createdAt")
    @Mapping(target = "fechaEnvio", source = "fechaEnvio")
    NotificacionEntity toEntity(NotificacionDTO dto);

    @Mapping(target = "usuarioId", source = "usuario.id")
    @Mapping(target = "titulo", source = "titulo")
    @Mapping(target = "mensaje", source = "mensaje")
    @Mapping(target = "tipo", source = "tipo")
    @Mapping(target = "leida", source = "estado", qualifiedByName = "estadoToBoolean")
    @Mapping(target = "canalEnvio", ignore = true)
    @Mapping(target = "createdAt", source = "fechaCreacion")
    @Mapping(target = "updatedAt", ignore = true)
    NotificacionDTO toDTO(NotificacionEntity entity);

    /**
     * Convierte lista de NotificacionEntity a lista de NotificacionDTO
     */
    List<NotificacionDTO> toDTOList(List<NotificacionEntity> entities);

    /**
     * Actualiza Entity desde DTO
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "usuario", source = "usuarioId", qualifiedByName = "usuarioIdToEntity")
    @Mapping(target = "titulo", source = "titulo")
    @Mapping(target = "mensaje", source = "mensaje")
    @Mapping(target = "tipo", source = "tipo")
    @Mapping(target = "estado", source = "leida", qualifiedByName = "booleanToEstado")
    @Mapping(target = "fechaCreacion", source = "createdAt")
    @Mapping(target = "fechaEnvio", source = "fechaEnvio")
    NotificacionEntity updateEntityFromDTO(NotificacionDTO dto, @MappingTarget NotificacionEntity entity);

    @Named("usuarioIdToEntity")
    default UsuarioEntity usuarioIdToEntity(Long usuarioId) {
        if (usuarioId == null) {
            return null;
        }
        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setId(usuarioId);
        return usuario;
    }

    @Named("booleanToEstado")
    default String booleanToEstado(Boolean leida) {
        return leida != null && leida ? "LEIDA" : "NO_LEIDA";
    }

    @Named("estadoToBoolean")
    default Boolean estadoToBoolean(String estado) {
        return "LEIDA".equals(estado);
    }
}
