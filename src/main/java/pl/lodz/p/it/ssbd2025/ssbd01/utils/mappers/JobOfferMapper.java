package pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers;

import jakarta.servlet.http.HttpServletRequest;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.PageDTOWithLinks;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.*;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Location;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.EmploymentType;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOffer;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Technology;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.matching.model.JobOfferWithMatchScore;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper (nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface JobOfferMapper {

    JobOfferMapper INSTANCE = Mappers.getMapper(JobOfferMapper.class);

    @Mapping(source = "technologies", target = "technologies", qualifiedByName = "mapTechnologies")
    @Mapping(source = "specialisation.name", target = "specialisationName")
    @Mapping(source = "location.name", target = "locationName")
    @Mapping(source = "company.name", target = "companyName")
    @Mapping(source = "company.email", target = "companyEmail")
    @Mapping(source = "company.imageUrl", target = "companyImageUrl")
    JobOfferDetailsOutputDTO toJobOfferDetailsOutputDto(JobOffer jobOffer);

    @Named("mapToJobOffer")
    @Mapping(source = "technologies", target = "technologies", qualifiedByName = "mapTechnologies")
    @Mapping(source = "specialisation.name", target = "specialisationName")
    @Mapping(source = "location.name", target = "locationName")
    @Mapping(source = "company.name", target = "companyName")
    @Mapping(source = "company.imageUrl", target = "companyImageUrl")
    JobOfferOutputDTO toJobOfferOutputDto(JobOffer jobOffer);

    @Mapping(source = "jobOffer", target = "jobOffer", qualifiedByName = "mapToJobOffer")
    JobOfferWithMatchScoreOutputDTO toJobOfferWithMatchScore(JobOfferWithMatchScore jobOfferWithMatchScore);

    @Mapping(target = "technologies", expression = "java(null)")
    JobOffer toJobOffer(JobOfferUpdateDTO jobOfferUpdateDTO);

    void updateJobOffer(JobOffer updatedFields, @MappingTarget JobOffer jobOffer);

    @Named("mapTechnologies")
    default Set<TechnologyOutputDTO> mapTechnologies(Set<Technology> technologies) {
        return technologies.stream()
                .map(TechnologyMapper.INSTANCE::toTechnologyOutputDTO)
                .collect(Collectors.toSet());
    }

    @Mapping(target = "technologies", ignore = true)
    @Mapping(target = "specialisation", ignore = true)
    @Mapping(target = "location", ignore = true)
    @Mapping(target = "company", ignore = true)
    JobOffer toJobOffer(JobOfferCreateDTO jobOfferCreateDTO);


    @Mapping(target = "title",source = "title")
    @Mapping(target = "content",source = "description")
    @Mapping(target = "location", source = "location", qualifiedByName = "mapLocation")
    @Mapping(target = "company.name",source = "company")
    @Mapping(target = "originUrl", source = "originUrl")
    @Mapping(target = "employmentType",source = "type",qualifiedByName = "mapType")
    @Mapping(target = "workMode", constant = "NO_PREFERENCE")
    @Mapping(target = "technologies", source = "technologies", qualifiedByName = "mapDtoToTechnologies")
    JobOffer toJobOffer(JobOfferSystemCreateDTO jobOfferSystemCreateDTO);


    @Named("mapDtoToTechnologies")
    default Set<Technology> mapDtoToTechnologies(List<TechnologyCreateDTO> technologyCreateDTOS) {
        return technologyCreateDTOS.stream()
                .map(TechnologyMapper.INSTANCE::toTechnology)
                .collect(Collectors.toSet());
    }

    @Named("mapLocation")
    default Location mapLocation(String location) {
        if (location == null || location.isBlank()) {
            return null;
        }
        Location loc = new Location();
        loc.setName(location);
        return loc;
    }

    @Named("mapType")
    default EmploymentType mapType(String type) {
        if (type == null) {
            return EmploymentType.NO_PREFERENCE;
        }
        return switch (type) {
            case "full-time" -> EmploymentType.FULL_TIME;
            case "part-time" -> EmploymentType.PART_TIME;
            default -> EmploymentType.NO_PREFERENCE;
        };
    }

    @Mapping(target = "content",source = "jobOfferHash.content")
    @Mapping(target = "state",source = "state")
    @Mapping(target = "originUrl",source = "originUrl")
    @Mapping(target = "jobOfferId",source = "id")
    @Mapping(target = "id",source = "jobOfferHash.id")
    JobOfferHashDTO toJobOfferHashDTO(JobOffer jobOffer);

    default PageDTOWithLinks<JobOfferOutputDTO> toPageResponse(Page<JobOffer> page, HttpServletRequest request) {
        List<JobOfferOutputDTO> dtoList = page.stream().map(INSTANCE::toJobOfferOutputDto).toList();

        String previousPageUrl = page.getNumber() == 0 ? null : request.getRequestURI().replace(ApplicationConsts.APPLICATION_CONTEXT, "")
                + "?page=" + (page.getNumber() - 1) + "&size=" + page.getSize();
        String nextPageUrl = page.isLast() ? null : request.getRequestURI().replace(ApplicationConsts.APPLICATION_CONTEXT, "")
                + "?page=" + (page.getNumber() + 1) + "&size=" + page.getSize();
        return new PageDTOWithLinks<>(
                dtoList,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast(),
                previousPageUrl,
                nextPageUrl
        );
    }

}
