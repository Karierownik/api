package pl.lodz.p.it.ssbd2025.ssbd01.config.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.InvalidEmailOrPasswordException;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.AccountService;

@RequiredArgsConstructor
@Service
public class CustomUserDetails implements UserDetailsService {

    private final AccountService accountService;

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        Account foundAccount = accountService.findByLogin(login).orElseThrow(InvalidEmailOrPasswordException::new);
        return org.springframework.security.core.userdetails.User.builder()
                .username(foundAccount.getEmail())
                .disabled(!foundAccount.isVerified())
                .password(foundAccount.getPasswordHash())
                .accountLocked(!foundAccount.isActive())
                .roles()
                .build();
    }
}
