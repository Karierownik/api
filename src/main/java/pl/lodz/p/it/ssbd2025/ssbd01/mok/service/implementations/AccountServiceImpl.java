package pl.lodz.p.it.ssbd2025.ssbd01.mok.service.implementations;

import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Role;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.mok.EmailAlreadyExistsException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.mok.LoginAlreadyExistsException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.RoleNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.MOKAccountRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.RoleRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.AccountService;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "mokTransactionManager")
public class AccountServiceImpl implements AccountService {
    private final MOKAccountRepository mokAccountRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public Account create(Account account, Set<RoleName> roleNames) {
        for (RoleName roleName : roleNames) {
            Role role = roleRepository.findByRoleName(roleName).orElseThrow(RoleNotFoundException::new);
            account.getRoles().add(role);
        }
        account.setPasswordHash(passwordEncoder.encode(account.getPasswordHash()));

        try {
            return mokAccountRepository.saveAndFlush(account);
        } catch (DataIntegrityViolationException e) {
            if (e.getCause() instanceof ConstraintViolationException eCause) {
                String constraintName = eCause.getConstraintName();
                if (constraintName != null && constraintName.contains("email")) {
                    throw new EmailAlreadyExistsException();
                } else if (constraintName != null && constraintName.contains("login")) {
                    throw new LoginAlreadyExistsException();
                }
            }
            throw e;
        }
    }

    @Override
    public List<Account> findAll(String email, RoleName roleName) {
        if (email != null && roleName != null) {
            return mokAccountRepository.findByEmailContainsAndRoles_RoleName(email, roleName);
        } else if (email != null) {
            return mokAccountRepository.findAllByEmailContains(email);
        } else if (roleName != null) {
            return mokAccountRepository.findAllByRoles_RoleName(roleName);
        }
        return mokAccountRepository.findAll();
    }

    @Override
    public Account findById(UUID id) {
        return mokAccountRepository.findById(id).orElseThrow(AccountNotFoundException::new);
    }

    @Override
    public Optional<Account> findByLogin(String login) {
        return mokAccountRepository.findByLogin(login);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public Account updateAccountData(UUID id, Account updatedFields) {
        Account account = mokAccountRepository.findById(id).orElseThrow(() -> new RuntimeException("Account not found"));
        if (updatedFields.getFirstName() != null) {
            account.setFirstName(updatedFields.getFirstName());
        }
        if (updatedFields.getLastName() != null) {
            account.setLastName(updatedFields.getLastName());
        }
        return mokAccountRepository.saveAndFlush(account);
    }
}
