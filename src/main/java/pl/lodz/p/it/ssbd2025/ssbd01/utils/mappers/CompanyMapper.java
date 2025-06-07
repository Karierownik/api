package pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanyCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Company;

@Mapper
public interface CompanyMapper {
    CompanyMapper INSTANCE = Mappers.getMapper(CompanyMapper.class);

    Company toCompany(CompanyCreateDTO companyCreateDTO);

}
