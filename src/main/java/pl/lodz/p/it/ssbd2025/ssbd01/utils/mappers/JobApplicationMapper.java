package pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.jobofferapplication.JobOfferApplicationOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobApplication;

@Mapper
public interface JobApplicationMapper {
    JobApplicationMapper INSTANCE = Mappers.getMapper(JobApplicationMapper.class);

    @Mapping(source = "profile.id", target = "profileId")
    @Mapping(source = "jobOffer.id", target = "jobOfferID")
    JobOfferApplicationOutputDTO toJobOfferApplicationOutputDTO(JobApplication jobApplication);


}
