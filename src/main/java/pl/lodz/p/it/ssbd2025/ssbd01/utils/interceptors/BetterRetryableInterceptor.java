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
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.LoggingAspect;

@Slf4j
@Aspect
@Component
@Order(Ordered.LOWEST_PRECEDENCE - 5)
public class BetterRetryableInterceptor {

    private int currentTry = 0;


    @Around(value = "@annotation(transactional) && @annotation(betterRetryable)", argNames = "joinPoint,transactional,betterRetryable")
    public Object retryWhenUnknownState(ProceedingJoinPoint joinPoint, Transactional transactional, BetterRetryable betterRetryable) throws Throwable {

        while(currentTry <= betterRetryable.maxTries()){
            TransactionLifecycleTracker transactionLifecycleTracker = new TransactionLifecycleTracker();
            BetterInterceptorRegistrator.transactionTracker.set(transactionLifecycleTracker);
            Object proceed;
            try{
                proceed = joinPoint.proceed();
            }
            catch(Throwable e){
                throw e;// if it throws so be it (state is rolled back and not unknown)
            }
            finally {
                BetterInterceptorRegistrator.transactionTracker.remove();
            }

            if(transactionLifecycleTracker.getStatus() != TransactionSynchronization.STATUS_COMMITTED){
                currentTry+=1;
                log.warn("Retrying transaction for: " + joinPoint.getSignature() + ", for: " + currentTry + " time");
                LoggingAspect.appendLog("Retrying transaction for: " + joinPoint.getSignature() + ", for: " + currentTry + " time", LoggingAspect.YELLOW);

                continue;
            }
            return proceed;
        }
        return joinPoint.proceed();
    }

}
