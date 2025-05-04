package pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers;

import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountCreateCandidateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountCreateWithRolesDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountUpdateInfoDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Role;

import java.util.List;
import java.util.Set;

@Mapper
public interface AccountMapper {

    AccountMapper INSTANCE = Mappers.getMapper(AccountMapper.class);


    @Mapping(source = "password", target = "passwordHash")
    @Mapping(expression = "java(language.substring(0, 2))", target = "language")
    Account AccountCreateBasicDTO_ToAccount(AccountCreateCandidateDTO accountCreateCandidateDTO, @Context String language);


    @Mapping(source = "password", target = "passwordHash")
    @Mapping(expression = "java(language.substring(0, 2))", target = "language")
    Account AccountCreateWithRolesDTO_ToAccount(AccountCreateWithRolesDTO accountCreateWithRolesDTO, @Context String language);


    @Mapping(source = "roles", target = "roles", qualifiedByName = "mapRoles")
    AccountOutputDTO toAccountOutputDTO(Account account);

    @Named("mapRoles")
    default List<String> mapRoles(Set<Role> roles) {
        return roles.stream()
                .map(role -> role.getRoleName().toString())
                .toList();
    }

    Account toAccount(AccountUpdateInfoDTO accountUpdateInfoDTO);
}

