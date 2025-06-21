package pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.tree.TreeDomainDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.tree.TreeSpecialisationDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.tree.TreeTechnologyDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.TechnologyTreeProjection;

import java.util.*;

@Mapper(componentModel = "spring")
public interface TechnologyTreeMapper {

    TechnologyTreeMapper INSTANCE = Mappers.getMapper(TechnologyTreeMapper.class);

    @Mapping(target = "id", source = "domainId")
    @Mapping(target = "name", source = "domainName")
    @Mapping(target = "description", source = "domainDescription")
    @Mapping(target = "specialisations", ignore = true)
    TreeDomainDTO toDomainDTO(TechnologyTreeProjection projection);

    @Mapping(target = "id", source = "specializationId")
    @Mapping(target = "name", source = "specializationName")
    @Mapping(target = "description", source = "specializationDescription")
    @Mapping(target = "technologies", ignore = true)
    TreeSpecialisationDTO toSpecializationDTO(TechnologyTreeProjection projection);

    @Mapping(target = "id", source = "technologyId")
    @Mapping(target = "name", source = "technologyName")
    @Mapping(target = "description", source = "technologyDescription")
    @Mapping(target = "jobOfferCount", source = "technologyJobOfferCount")
    @Mapping(target = "imageUrl", source = "technologyImageUrl")
    TreeTechnologyDTO toTechnologyDTO(TechnologyTreeProjection projection);


    default List<TreeDomainDTO> toDomainHierarchy(List<TechnologyTreeProjection> projections) {
        Map<UUID, TreeDomainDTO> domainMap = new LinkedHashMap<>();
        Map<UUID, TreeSpecialisationDTO> specMap = new HashMap<>();

        for (TechnologyTreeProjection projection : projections) {
            TreeDomainDTO domainDTO = domainMap.computeIfAbsent(
                    projection.getDomainId(),
                    id -> toDomainDTO(projection)
            );

            if (projection.getSpecializationId() == null) {
                continue;
            }

            TreeSpecialisationDTO specDTO = specMap.computeIfAbsent(
                    projection.getSpecializationId(),
                    id -> {
                        TreeSpecialisationDTO newSpec = toSpecializationDTO(projection);
                        domainDTO.specialisations().add(newSpec);
                        return newSpec;
                    }
            );

            if (projection.getTechnologyId() == null) {
                continue;
            }

            if (specDTO.technologies().stream()
                    .noneMatch(t -> t.id().equals(projection.getTechnologyId()))) {
                specDTO.technologies().add(toTechnologyDTO(projection));
            }
        }

        return new ArrayList<>(domainMap.values());
    }
}

