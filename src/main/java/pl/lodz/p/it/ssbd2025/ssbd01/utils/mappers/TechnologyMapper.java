package pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyOutputForUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Technology;

@Mapper
public interface TechnologyMapper {

    TechnologyMapper INSTANCE = Mappers.getMapper(TechnologyMapper.class);

    TechnologyOutputDTO toTechnologyOutputDTO(Technology technology);

    TechnologyOutputForUpdateDTO toTechnologyOutputForUpdateDTO(Technology technology);

    Technology toTechnology(TechnologyCreateDTO technologyCreateDTO);

    Technology toTechnology(TechnologyUpdateDTO technologyUpdateDTO);
}
