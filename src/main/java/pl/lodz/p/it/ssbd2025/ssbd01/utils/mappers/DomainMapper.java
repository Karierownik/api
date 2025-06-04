package pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.domain.DomainOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Domain;

@Mapper
public interface DomainMapper {

    DomainMapper INSTANCE = Mappers.getMapper(DomainMapper.class);

    DomainOutputDTO toDomainOutputDTO(Domain domain);
}
