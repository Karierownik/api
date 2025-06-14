package pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers;

import org.mapstruct.Mapper;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.EnumValueOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.EmploymentType;

@Mapper
public interface EmploymentTypeMapper {
    EmploymentTypeMapper INSTANCE = org.mapstruct.factory.Mappers.getMapper(EmploymentTypeMapper.class);

    EnumValueOutputDTO toEmploymentTypeOutputDTO(EmploymentType employmentType);
}
