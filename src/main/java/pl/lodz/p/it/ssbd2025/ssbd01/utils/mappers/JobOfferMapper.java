package pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferDetailsOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOffer;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Technology;

import java.util.List;
import java.util.Set;

@Mapper
public interface JobOfferMapper {

    JobOfferMapper INSTANCE = Mappers.getMapper(JobOfferMapper.class);

    @Mapping(source = "technologies", target = "technologies", qualifiedByName = "mapTechnologies")
    @Mapping(source = "specialisation.name", target = "specialisationName")
    @Mapping(source = "location.name", target = "locationName")
    JobOfferDetailsOutputDTO toJobOfferDetailsOutputDto(JobOffer jobOffer);

    @Named("mapTechnologies")
    default List<String> mapTechnologies(Set<Technology> technologies) {
        return technologies.stream()
                .map(Technology::getName)
                .toList();
    }

}
