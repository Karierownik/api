package pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers;

import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;

public class AccountMapper {

    public static AccountOutputDTO toAccountOutputDTO(Account account) {
        return new AccountOutputDTO(account.getLogin(),
                account.getEmail(),
                account.getFirstName(),
                account.getLastName(),
                account.isActive(),
                account.isVerified(),
                account.getRoles().stream().map(role -> role.getRoleName().toString()).toList()
        );
    }


}
