package pl.lodz.p.it.ssbd2025.ssbd01.config.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.InvalidEmailOrPasswordException;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.MOKAccountRepository;

@RequiredArgsConstructor
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final MOKAccountRepository accountRepository;

    @Transactional(propagation = Propagation.REQUIRED, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        return accountRepository.findByLogin(login).orElseThrow(InvalidEmailOrPasswordException::new);
    }
}
