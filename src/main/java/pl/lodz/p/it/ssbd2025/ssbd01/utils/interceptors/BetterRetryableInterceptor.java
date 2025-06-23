package pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Slf4j
@Aspect
@Component
@Order(Ordered.LOWEST_PRECEDENCE - 5)
public class BetterRetryableInterceptor {

    public static final ThreadLocal<Integer> currentTry = ThreadLocal.withInitial(() -> 1);


    @Around(value = "@annotation(transactional) && @annotation(betterRetryable)", argNames = "joinPoint,transactional,betterRetryable")
    public Object retryWhenUnknownState(ProceedingJoinPoint joinPoint, Transactional transactional, BetterRetryable betterRetryable) throws Throwable {

        while(currentTry.get() <= betterRetryable.maxTries()){
            TransactionLifecycleTracker transactionLifecycleTracker = new TransactionLifecycleTracker();
            TransactionSynchronizationManager.registerSynchronization(transactionLifecycleTracker);
            Object proceed;
            try{
                proceed = joinPoint.proceed();
            }
            catch(Throwable e){
                currentTry.remove();
                throw e;// if it throws so be it (state is rolled back and not unknown)
            }

            if(transactionLifecycleTracker.getStatus() == TransactionSynchronization.STATUS_UNKNOWN){
                log.warn("Retrying transaction for: " + joinPoint.getSignature() + ", for: " + currentTry.get() + " time");
                currentTry.set(currentTry.get() + 1);
                continue;
            }

            currentTry.remove();
            return proceed;
        }

        currentTry.remove();
        return joinPoint.proceed();
    }

}
