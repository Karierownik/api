package pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.jobofferapplication.JobOfferApplicationOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.jobofferapplication.JobOfferShortApplicationOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobApplication;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOffer;

@Mapper
public interface JobApplicationMapper {
    JobApplicationMapper INSTANCE = Mappers.getMapper(JobApplicationMapper.class);

    @Mapping(source = "jobOffer", target = "jobOffer", qualifiedByName = "mapFromJobOffer")
    JobOfferApplicationOutputDTO toJobOfferApplicationOutputDTO(JobApplication jobApplication);

    @Mapping(source = "jobApplication.createdAt", target = "createdAt")
    JobOfferShortApplicationOutputDTO toJobOfferShortApplicationOutputDTO(JobApplication jobApplication, Boolean applied);

    @Named("mapFromJobOffer")
    default JobOfferOutputDTO mapJobOffer(JobOffer jobOffer) {
        return JobOfferMapper.INSTANCE.toJobOfferOutputDto(jobOffer);
    }
}
