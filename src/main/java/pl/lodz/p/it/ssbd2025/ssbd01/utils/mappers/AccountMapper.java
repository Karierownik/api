package pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers;

import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountCreateAnyDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountCreateCandidateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountUpdateInfoDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Role;

import java.util.List;
import java.util.Set;

@Mapper
public interface AccountMapper {

    AccountMapper INSTANCE = Mappers.getMapper(AccountMapper.class);


    @Mapping(source = "login", target = "login")
    @Mapping(source = "password", target = "passwordHash")
    @Mapping(source = "email", target = "email")
    @Mapping(source = "firstName", target = "firstName")
    @Mapping(source = "lastName", target = "lastName")
    @Mapping(expression = "java(language.substring(0, 2))", target = "language")
    Account createCandidateToAccount(AccountCreateCandidateDTO accountCreateCandidateDTO, @Context String language);

    @Mapping(source = "login", target = "login")
    @Mapping(source = "password", target = "passwordHash")
    @Mapping(source = "email", target = "email")
    @Mapping(source = "firstName", target = "firstName")
    @Mapping(source = "lastName", target = "lastName")
    @Mapping(expression = "java(language.substring(0, 2))", target = "language")
    Account createAnyToAccount(AccountCreateAnyDTO accountCreateAnyDTO, @Context String language);


    @Mapping(source = "id", target = "id")
    @Mapping(source = "version", target = "version")
    @Mapping(source = "login", target = "login")
    @Mapping(source = "email", target = "email")
    @Mapping(source = "firstName", target = "firstName")
    @Mapping(source = "lastName", target = "lastName")
    @Mapping(source = "active", target = "active")
    @Mapping(source = "verified", target = "verified")
    @Mapping(source = "roles", target = "roles", qualifiedByName = "mapRoles")
    @Mapping(source = "language", target = "language")
    AccountOutputDTO toAccountOutputDTO(Account account);

    @Named("mapRoles")
    default List<String> mapRoles(Set<Role> roles) {
        return roles.stream()
                .map(role -> role.getRoleName().toString())
                .toList();
    }

    @Mapping(source = "firstName", target = "firstName")
    @Mapping(source = "lastName", target = "lastName")
    Account toAccount(AccountUpdateInfoDTO accountUpdateInfoDTO);
}

