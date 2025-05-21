package pl.lodz.p.it.ssbd2025.ssbd01.utils.schedulers;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.AccountService;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Transactional(propagation = Propagation.REQUIRED, transactionManager = "mokTransactionManager")
public class AccountScheduler {

    private final AccountService accountService;

    @Value("${accounts.without.activity.block.days}")
    private int withoutActivityBlockDays;

    @Value("${accounts.unverified.deletion.hours}")
    private int unverifiedDeletionHours;

    @Async
    @Scheduled(fixedDelayString = "${accounts.verification.interval.hours}", initialDelayString = "${accounts.verification.initial.delay.hours}", timeUnit = TimeUnit.HOURS)
    public void removeUnverifiedAccounts() {
        setSystemAuthentication();
        try {
            accountService.removeUnverifiedAccounts(unverifiedDeletionHours);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Async
    @Scheduled(fixedDelayString = "${accounts.temporary.block.verification.interval.minutes}", initialDelayString = "15", timeUnit = TimeUnit.MINUTES)
    public void removeExpiredTemporaryBlocks() {
        setSystemAuthentication();
        try {
            accountService.removeExpiredTemporaryBlocks();
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Async
    @Scheduled(fixedDelayString = "${accounts.without.activity.interval.days}", timeUnit = TimeUnit.DAYS)
    public void blockInactiveAccounts() {
        setSystemAuthentication();
        try {
            accountService.blockInactiveAccounts(withoutActivityBlockDays);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private void setSystemAuthentication() {
        var authorities = List.of(new SimpleGrantedAuthority("ROLE_SYSTEM"));
        var auth = new UsernamePasswordAuthenticationToken("system", null, authorities);
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
    }
}
