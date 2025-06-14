package pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.EnumValueOutputDTO;

@Mapper
public interface EnumValueMapper {

    EnumValueMapper INSTANCE = Mappers.getMapper(EnumValueMapper.class);

    EnumValueOutputDTO toEnumValueOutputDTO(String name);
}
