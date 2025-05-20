package pl.lodz.p.it.ssbd2025.ssbd01.utils.schedulers;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.AccountService;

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
        accountService.removeUnverifiedAccounts(unverifiedDeletionHours);
    }

    @Async
    @Scheduled(fixedDelayString = "${accounts.temporary.block.verification.interval.minutes}", initialDelayString = "15", timeUnit = TimeUnit.MINUTES)
    public void removeExpiredTemporaryBlocks() {
        accountService.removeExpiredTemporaryBlocks();
    }

    @Async
    @Scheduled(fixedDelayString = "${accounts.without.activity.interval.days}", timeUnit = TimeUnit.DAYS)
    public void blockInactiveAccounts() {
        accountService.blockInactiveAccounts(withoutActivityBlockDays);
    }
}
