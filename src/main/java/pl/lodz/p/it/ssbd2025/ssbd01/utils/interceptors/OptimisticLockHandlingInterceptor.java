package pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors;

import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Component;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.AppOptimisticLockException;

@Aspect
@Order(Ordered.LOWEST_PRECEDENCE - 100)
@Component
public class OptimisticLockHandlingInterceptor {

    @Pointcut(
            "execution(* (@pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors.OptimisticLockHandling *).*(..))"
    )
    public void optimisticLockMethodsPointcut() {}

    @AfterThrowing(pointcut = "optimisticLockMethodsPointcut()", throwing = "ex")
    public void handleOptimisticLockException(ObjectOptimisticLockingFailureException ex) {
        throw new AppOptimisticLockException();
    }
}
