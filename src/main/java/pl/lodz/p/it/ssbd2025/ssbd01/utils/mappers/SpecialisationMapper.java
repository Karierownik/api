package pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationOutputForUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Specialisation;

@Mapper
public interface SpecialisationMapper {

    SpecialisationMapper INSTANCE = Mappers.getMapper(SpecialisationMapper.class);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    Specialisation toSpecialisation(SpecialisationCreateDTO specialisationCreateDTO);

    @Mapping(target = "domain", ignore = true)
    Specialisation toSpecialisation(SpecialisationUpdateDTO specialisationDTO);

    SpecialisationOutputForUpdateDTO toSpecialisationOutputForUpdateDTO(Specialisation specialisation);

    SpecialisationOutputDTO toSpecialisationOutputDTO(Specialisation specialisation);

}
