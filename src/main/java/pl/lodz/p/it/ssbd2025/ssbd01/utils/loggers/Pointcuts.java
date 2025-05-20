package pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers;

import org.aspectj.lang.annotation.Pointcut;

public class Pointcuts {
    // This pointcut defines which methods are affected by this interceptor (all SpringData repositories)
    @Pointcut(
            "execution(public * org.springframework.data.repository.Repository+.*(..))"
    )
    public void allRepositoryMethods() {
    }

    @Pointcut("within(@org.springframework.web.bind.annotation.RestControllerAdvice *)")
    public void allControllerAdviceClasses() {}

    // This pointcut defines which methods are affected by this interceptor
    // First  part: methods explicitly annotated with @MethodCallLogged
    // Second part: methods from classes annotated with @MethodCallLogged
    @Pointcut(
            "execution(@pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged * *(..)) " +
                    "|| within(@pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged *)"
    )
    public void methodCallLoggedAnnotatedMethods() {}

    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *)")
    public void controller() {
    }

    @Pointcut("execution(* *.*(..))")
    public void methodPointcut() {
    }

}
