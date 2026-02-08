package org.coworking.persistence.mapper;

import org.coworking.domain.dto.PagoDTO;
import org.coworking.persistence.entity.PagoEntity;
import org.coworking.persistence.entity.ReservaEntity;
import org.coworking.persistence.entity.UsuarioEntity;
import org.mapstruct.*;
import org.mapstruct.ReportingPolicy;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Mapper para conversiones entre PagoEntity y PagoDTO usando MapStruct
 */
@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.WARN,
        unmappedSourcePolicy = ReportingPolicy.IGNORE
)
public interface PagoMapper {

    /**
     * Convierte PagoEntity a PagoDTO
     */
    @Mapping(target = "usuarioId", source = "usuarioId.id")
    @Mapping(target = "reservaId", source = "reservaEntity.id")
    PagoDTO toDTO(PagoEntity entity);

    /**
     * Convierte lista de PagoEntity a lista de PagoDTO
     */
    List<PagoDTO> toDTOList(List<PagoEntity> entities);

    /**
     * Convierte PagoDTO a PagoEntity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "fechaPago", ignore = true)
    @Mapping(target = "usuarioId", source = "usuarioId", qualifiedByName = "createUsuarioEntityFromId")
    @Mapping(target = "reservaEntity", source = "reservaId", qualifiedByName = "createReservaEntityFromId")
    PagoEntity toEntity(PagoDTO pagoDTO);

    /**
     * Actualiza PagoEntity existente con datos de PagoDTO
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "fechaPago", ignore = true)
    @Mapping(target = "usuarioId", ignore = true)
    @Mapping(target = "reservaEntity", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDTO(PagoDTO pagoDTO, @MappingTarget PagoEntity entity);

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
     * Método auxiliar: Crea ReservaEntity con solo el ID
     */
    @Named("createReservaEntityFromId")
    default ReservaEntity createReservaEntityFromId(Long reservaId) {
        if (reservaId == null) {
            return null;
        }
        ReservaEntity reserva = new ReservaEntity();
        reserva.setId(reservaId);
        return reserva;
    }
}
