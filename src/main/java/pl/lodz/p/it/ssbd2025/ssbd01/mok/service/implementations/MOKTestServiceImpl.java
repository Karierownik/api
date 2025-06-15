package pl.lodz.p.it.ssbd2025.ssbd01.mok.service.implementations;

import jakarta.servlet.http.Cookie;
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
import pl.lodz.p.it.ssbd2025.ssbd01.utils.providers.AuthProvider;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Transactional(transactionManager = "mokTransactionManager", propagation = Propagation.REQUIRES_NEW, readOnly = false)
@Service
@Profile("test")
@AllArgsConstructor
public class MOKTestServiceImpl {

    AuthProvider authProvider;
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
        account.getRoles().add(findByRoleName(RoleName.CANDIDATE));
        account.setPasswordChangeRequired(true);
        account.setVerified(true);
        account.setLanguage("en");
        mokAccountRepository.save(account);
        return account;
    }

    public Token findByAccountIdAndTokenType(UUID accountId, TokenType tokenType) {
        return tokenRepository.findByAccount_IdAndTokenType(accountId, tokenType).orElseThrow(TokenNotFoundException::new);
    }


    public Account createCandidate() {
        Account candidate = new Account("candidate", passwordEncoder.encode("P@ssw0rd!"), "candidate@gmail.com", "candidate", "candidate", "PL");
        candidate.setActive(true);
        candidate.setVerified(true);
        candidate.setBlockedTill(null);
        candidate.setLanguage("en");
        Role role = findByRoleName(RoleName.CANDIDATE);
        candidate.getRoles().add(role);
        candidate = saveAndFlush(candidate);
        return candidate;
    }

    public Account createModerator() {
        Account moderator = new Account("moderator", passwordEncoder.encode("P@ssw0rd!"), "moderator@gmail.com", "moderator", "moderator", "PL");
        moderator.setActive(true);
        moderator.setVerified(true);
        moderator.setBlockedTill(null);
        moderator.setLanguage("en");
        Role role = findByRoleName(RoleName.MODERATOR);
        moderator.getRoles().add(role);
        moderator = saveAndFlush(moderator);
        return moderator;
    }

    public Account createAdmin() {
        Account admin = new Account("admin", passwordEncoder.encode("P@ssw0rd!"), "admin@gmail.com", "admin", "admin", "PL");
        admin.setActive(true);
        admin.setVerified(true);
        admin.setBlockedTill(null);
        admin.setLanguage("pl");
        Role role = findByRoleName(RoleName.ADMIN);
        admin.getRoles().add(role);
        admin = saveAndFlush(admin);
        return admin;
    }

    public Account create2FAAccount() {
        Account twoFactorAccount = new Account("twoFactorAccount", passwordEncoder.encode("P@ssw0rd!"), "twoFactorAccount@gmail.com", "twoFactorAccount", "twoFactorAccount", "PL");
        twoFactorAccount.setActive(true);
        twoFactorAccount.setVerified(true);
        twoFactorAccount.setBlockedTill(null);
        twoFactorAccount.setLanguage("pl");
        twoFactorAccount.setTwoFactorEnabled(true);
        Role role = findByRoleName(RoleName.CANDIDATE);
        twoFactorAccount.getRoles().add(role);
        twoFactorAccount = saveAndFlush(twoFactorAccount);
        return twoFactorAccount;
    }

    public Cookie create2FACookie(Account account, int plusMinutes, String twoFactorCode) {
        Cookie twoFactorCookie = authProvider.createTwoFactorAuthCookie(account);

        Token token = new Token(TokenType.TWO_FACTOR_AUTH, account, LocalDateTime.now().plusMinutes(plusMinutes));
        token.setContent(passwordEncoder.encode(twoFactorCode));
        saveAndFlush(token);
        return twoFactorCookie;
    }
}
