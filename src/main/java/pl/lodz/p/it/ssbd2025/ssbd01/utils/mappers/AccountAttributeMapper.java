package pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountAttributeDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.AccountAttribute;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Attribute;

@Mapper
public interface AccountAttributeMapper {
    AccountAttributeMapper INSTANCE = Mappers.getMapper(AccountAttributeMapper.class);

    @Mapping(source = "attribute.name", target = "name")
    @Mapping(source = "value", target = "value")
    public AccountAttributeDTO toAccountAttributeDto(AccountAttribute accountAttribute);

    @Mapping(source = "name", target = "attribute", qualifiedByName = "nameToAttribute")
    @Mapping(source = "value", target = "value")
    public AccountAttribute toAccountAttribute(AccountAttributeDTO accountAttributeDTO);

    @Named("nameToAttribute")
    default Attribute mapName(String name) {
        Attribute attribute = new Attribute();
        attribute.setName(name);
        return attribute;
    }
}
