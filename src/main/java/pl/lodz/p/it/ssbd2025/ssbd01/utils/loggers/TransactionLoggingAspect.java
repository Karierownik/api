package pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers;

import groovy.util.logging.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.UUID;

@Aspect
@Component
@Slf4j
@Order(Ordered.LOWEST_PRECEDENCE)
public class TransactionLoggingAspect {


    @Before(" @annotation(transactional)")
    public void logTransactionStart(JoinPoint joinPoint, Transactional transactional) {
        LoggingAspect.startTransaction();
        String id = UUID.randomUUID().toString().substring(0, 8);

        StringBuilder sb = new StringBuilder();

        sb.append(transactional.readOnly() ? "RO" : "RW").append(" transaction [").append(id).append("] started for: ");
        sb.append(joinPoint.getSignature().toShortString());
        sb.append("  With propagation:").append(transactional.propagation());

        TransactionSynchronizationManager.registerSynchronization(new TransactionLifecycleLogger(id));
        LoggingAspect.appendLog(TransactionSynchronizationManager.getCurrentTransactionName(), LoggingAspect.CYAN);

        LoggingAspect.appendLog(sb.toString(), transactional.readOnly() ? LoggingAspect.CYAN : LoggingAspect.PURPLE);
    }
}