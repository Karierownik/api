package pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers;

import org.mapstruct.*;
import org.mapstruct.factory.Mappers;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.*;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Role;

import java.util.List;
import java.util.Set;

@Mapper
public interface AccountMapper {

    AccountMapper INSTANCE = Mappers.getMapper(AccountMapper.class);


    @Mapping(source = "password", target = "passwordHash")
    @Mapping(expression = "java(language.substring(0, 2))", target = "language")
    Account toAccount(AccountCreateCandidateDTO accountCreateCandidateDTO, @Context String language);


    @Mapping(source = "password", target = "passwordHash")
    @Mapping(expression = "java(language.substring(0, 2))", target = "language")
    Account toAccount(AccountCreateWithRolesDTO accountCreateWithRolesDTO, @Context String language);


    @Mapping(source = "roles", target = "roles", qualifiedByName = "mapRoles")
    AccountOutputDTO toAccountOutputDTO(Account account);

    @Mapping(source = "roles", target = "roles", qualifiedByName = "mapRoles")
    AccountOutputSelfDTO toAccountOutputSelfDTO(Account account);

    @Named("mapRoles")
    default List<String> mapRoles(Set<Role> roles) {
        return roles.stream()
                .map(role -> role.getRoleName().toString())
                .toList();
    }

    Account toAccount(AccountUpdateInfoDTO accountUpdateInfoDTO);

    Account toAccount(AccountUpdateSelfInfoDTO accountUpdateSelfInfoDTO);

    // entity to entity

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "login", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "modifiedAt", ignore = true)
    @Mapping(target = "modifiedBy", ignore = true)
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "authorities", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "username", ignore = true)
    @Mapping(target = "accountNonExpired", ignore = true)
    @Mapping(target = "accountNonLocked", ignore = true)
    @Mapping(target = "credentialsNonExpired", ignore = true)
    @Mapping(target = "enabled", ignore = true)
    void updateAccount(Account source, @MappingTarget Account target);

//    @AfterMapping
//    default void updateRolesIfNotEmpty(Account source, @MappingTarget Account target) {
//        if (source.getRoles() != null && !source.getRoles().isEmpty()) {
//            target.setRoles(new java.util.HashSet<>(source.getRoles()));
//        }
//    }


}

