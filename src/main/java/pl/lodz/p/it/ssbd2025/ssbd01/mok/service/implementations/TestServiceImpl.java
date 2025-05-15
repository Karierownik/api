package pl.lodz.p.it.ssbd2025.ssbd01.mok.service.implementations;

import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Role;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Token;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.MOKAccountRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.MOKLoginAttemptRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.RoleRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.TokenRepository;

@Transactional(transactionManager = "mokTransactionManager", propagation = Propagation.REQUIRES_NEW, readOnly = false)
@Service
@Profile("test")
@AllArgsConstructor
public class TestServiceImpl {

    MOKAccountRepository mokAccountRepository;
    MOKLoginAttemptRepository mokLoginAttemptRepository;
    TokenRepository tokenRepository;
    RoleRepository roleRepository;
    PasswordEncoder passwordEncoder;

    public void deleteAllInBatch() {
        tokenRepository.deleteAllInBatch();
        mokLoginAttemptRepository.deleteAllInBatch();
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

    public Role saveAndFlush(Role role) {
        return roleRepository.saveAndFlush(role);
    }

    public Token saveAndFlush(Token token) {
        return tokenRepository.saveAndFlush(token);
    }

    public Account findByLogin(String login) {
        return mokAccountRepository.findByLogin(login).orElseThrow(AccountNotFoundException::new);
    }
}
