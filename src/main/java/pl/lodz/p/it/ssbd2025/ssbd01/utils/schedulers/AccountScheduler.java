package pl.lodz.p.it.ssbd2025.ssbd01.utils.schedulers;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Token;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.MOKAccountRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.TokenRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.email.MailService;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class AccountScheduler {

    private final MOKAccountRepository mokAccountRepository;
    private final TokenRepository tokenRepository;
    private final MailService mailService;

    @Value("${accounts.unverified.deletion.days}")
    private int unverifiedDeletionDays;

    @Async
    @Scheduled(fixedDelayString = "${accounts.verification.interval.hours}", initialDelayString = "${accounts.verification.initial.delay.hours}", timeUnit = TimeUnit.HOURS)
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    public void removeUnverifiedAccounts() {
        List<Account> unverifiedAccounts = mokAccountRepository.findAllByVerified(false);
        for (Account account : unverifiedAccounts) {
            if (Duration.between(account.getCreatedAt(), LocalDateTime.now()).toHours() >= unverifiedDeletionDays) {
                Locale lang = Locale.forLanguageTag(account.getLanguage());
                mailService.sendAccountRemovedMail(account.getEmail(), lang, account.getLogin());
                List<Token> tokens = tokenRepository.findAllByAccount_Id(account.getId());
                tokenRepository.deleteAll(tokens);
                mokAccountRepository.delete(account);
            }
        }
    }

    @Async
    @Scheduled(fixedDelayString = "${accounts.temporary.block.verification.interval.minutes}", initialDelayString = "15", timeUnit = TimeUnit.MINUTES)
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    public void removeExpiredTemporaryBlocks() {
        List<Account> accounts = mokAccountRepository.findAccountsByBlockedTillIsNotNullAndBlockedTillIsBefore(LocalDateTime.now());
        for (Account account : accounts) {
            account.setBlockedTill(null);
            mokAccountRepository.saveAndFlush(account);
            Locale lang = Locale.forLanguageTag(account.getLanguage());
            Thread.ofVirtual().start(() -> mailService.sendAccountTemporaryUnblockedMail(account.getEmail(), lang, account.getLogin()));
        }
    }
}
