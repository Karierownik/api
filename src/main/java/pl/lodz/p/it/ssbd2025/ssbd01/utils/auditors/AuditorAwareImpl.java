package pl.lodz.p.it.ssbd2025.ssbd01.utils.auditors;

import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;

import java.util.Optional;

public class AuditorAwareImpl implements AuditorAware<Account> {

    @Override
    public Optional<Account> getCurrentAuditor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }
        return Optional.ofNullable(authentication.getPrincipal())
                .filter(principal -> principal instanceof Account)
                .map(principal -> (Account) principal);
    }
}
