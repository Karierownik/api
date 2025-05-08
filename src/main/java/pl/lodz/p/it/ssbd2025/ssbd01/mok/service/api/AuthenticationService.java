package pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api;

import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;

public interface AuthenticationService {

    Account login(String username, String password);

    Account verifyTwoFactorAuth(String authCode, String username);
}
