package pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers;

import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountUpdateInfoDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;

public class AccountMapper {
    private AccountMapper() {
    }

    public static AccountOutputDTO toAccountOutputDTO(Account account) {

        return new AccountOutputDTO(
                account.getId(),
                account.getVersion(),
                account.getLogin(),
                account.getEmail(),
                account.getFirstName(),
                account.getLastName(),
                account.isActive(),
                account.isVerified(),
                account.getRoles().stream().map(role -> role.getRoleName().toString()).toList(),
                account.getLanguage()
        );
    }

    public static Account toAccount(AccountUpdateInfoDTO accountUpdateInfoDTO) {
        return Account.builder()
                .firstName(accountUpdateInfoDTO.getFirstName())
                .lastName(accountUpdateInfoDTO.getLastName()).build();
    }
}
