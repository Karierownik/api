package pl.lodz.p.it.ssbd2025.ssbd01.mok.service.implementations;

import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.*;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AttributeNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.RoleNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.TokenNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.*;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.TokenService;

import java.util.Set;
import java.util.UUID;

@Transactional(transactionManager = "mokTransactionManager", propagation = Propagation.REQUIRES_NEW, readOnly = false)
@Service
@Profile("test")
@AllArgsConstructor
public class MOKTestServiceImpl {

    private final TokenService tokenService;
    MOKAccountRepository mokAccountRepository;
    MOKLoginAttemptRepository mokLoginAttemptRepository;
    MOKAccountAttributeRepository mokAccountAttributeRepository;
    MOKAttributeRepository mokAttributeRepository;
    TokenRepository tokenRepository;
    RoleRepository roleRepository;
    PasswordEncoder passwordEncoder;

    public void deleteAllInBatch() {
        tokenRepository.deleteAllInBatch();
        mokLoginAttemptRepository.deleteAllInBatch();
        mokAccountAttributeRepository.deleteAllInBatch();
        mokAccountRepository.deleteAllInBatch();
    }

    public Account saveAndFlush(Account account) {
        return mokAccountRepository.saveAndFlush(account);
    }

    public Role findByRoleName(RoleName roleName) {
        return roleRepository.findByRoleName(roleName).orElseGet(() ->
                roleRepository.saveAndFlush(new Role(roleName))
        );
    }

    public AccountAttribute findByAttributeName(String login, String attributeName) {
        Account account = mokAccountRepository.findByLogin(login).orElseThrow(AccountNotFoundException::new);
        Attribute attribute = mokAttributeRepository.findByName(attributeName).orElseThrow(AttributeNotFoundException::new);
        return mokAccountAttributeRepository.findById(new AccountAttributeId(account.getId(), attribute.getId())).orElseThrow(AttributeNotFoundException::new);
    }

    public Account createAccountWithRoles(Account account, Set<RoleName> roleNames) {
        for (RoleName roleName : roleNames) {
            Role role = roleRepository.findByRoleName(roleName).orElseThrow(RoleNotFoundException::new);
            account.getRoles().add(role);
        }
        return mokAccountRepository.saveAndFlush(account);
    }

    public Role saveAndFlush(Role role) {
        return roleRepository.saveAndFlush(role);
    }

    public Token saveAndFlush(Token token) {
        return tokenRepository.saveAndFlush(token);
    }

    public Account findByLogin(String login) {
        return mokAccountRepository.findByLogin(login).orElseThrow(AccountNotFoundException::new);
    }

    public void createTwoFactorAuthToken(Account admin, String twoFactorCode) {
        tokenService.createTwoFactorAuthToken(admin, twoFactorCode);
    }

    public Account findAccountWithLocationByLogin(String login) {
        Account account = mokAccountRepository.findByLogin(login).orElseThrow(AccountNotFoundException::new);
        if (account.getLocation() != null) {
            account.getLocation().getName();
        }
        return account;
    }

    public Account createAccountWithPasswordChangeRequired() {
        String passwordHash = passwordEncoder.encode("P@ssw0rd!");
        Account account = new Account("passwordchangerequired", passwordHash, "passwordchangerequired@gmail.com", "Admin", "Admin", "PL");
        account.setPasswordChangeRequired(true);
        account.setVerified(true);
        mokAccountRepository.save(account);
        return account;
    }

    public Token findByAccountIdAndTokenType(UUID accountId, TokenType tokenType) {
        return tokenRepository.findByAccount_IdAndTokenType(accountId, tokenType).orElseThrow(TokenNotFoundException::new);
    }

    public void createOneTimePasswordToken(Account moderator, String oneTimePassword) {
        tokenService.createOneTimePasswordToken(moderator, oneTimePassword);
    }

    public void createUnblockAfterInactivityToken(Account admin) {
        tokenService.createUnblockAfterInactivityToken(admin);
    }
}
