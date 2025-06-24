package pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.LoggingAspect;

@Slf4j
@Aspect
@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class BetterInterceptorRegistrator {

    public static final ThreadLocal<TransactionLifecycleTracker> transactionTracker = new ThreadLocal<>();


    @Before(value = "@annotation(transactional) && @annotation(betterRetryable)", argNames = "transactional,betterRetryable")
    public void registerTransactionTracker(Transactional transactional, BetterRetryable betterRetryable){
        LoggingAspect.appendLog("Transaction tracker registered for transaction started in:" + TransactionSynchronizationManager.getCurrentTransactionName(), LoggingAspect.RED);

        TransactionSynchronizationManager.registerSynchronization(transactionTracker.get());
    }

}
