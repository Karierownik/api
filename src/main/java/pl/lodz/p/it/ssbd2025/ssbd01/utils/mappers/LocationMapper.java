package pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.LocationOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Location;

@Mapper
public interface LocationMapper {

    LocationMapper INSTANCE = Mappers.getMapper(LocationMapper.class);

    LocationOutputDTO toLocationOutputDTO(Location location);

}