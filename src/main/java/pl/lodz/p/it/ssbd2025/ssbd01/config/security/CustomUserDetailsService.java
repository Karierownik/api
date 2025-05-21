package pl.lodz.p.it.ssbd2025.ssbd01.config.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.unauthorized.InvalidLoginOrPasswordException;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.MOKAccountRepository;

import java.time.LocalDateTime;

@RequiredArgsConstructor
@Service
@Transactional(propagation = Propagation.REQUIRED, readOnly = false, transactionManager = "mokTransactionManager")
public class CustomUserDetailsService implements UserDetailsService {

    private final MOKAccountRepository accountRepository;

    @Transactional(propagation = Propagation.REQUIRED, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        Account foundAccount = accountRepository.findByLogin(login).orElseThrow(InvalidLoginOrPasswordException::new);
        return org.springframework.security.core.userdetails.User.builder()
                .username(foundAccount.getLogin())
                .disabled(!foundAccount.isVerified())
                .password(foundAccount.getPasswordHash())
                .accountLocked(!foundAccount.isActive() || (foundAccount.getBlockedTill() != null && foundAccount.getBlockedTill().isAfter(LocalDateTime.now())))
                .roles()
                .build();
    }

}
