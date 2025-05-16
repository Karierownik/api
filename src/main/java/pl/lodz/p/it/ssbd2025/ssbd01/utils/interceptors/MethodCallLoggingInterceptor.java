package pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect @Order(Ordered.LOWEST_PRECEDENCE) //this is default, but let's be explicit. Going back from exception thrown, this logger should be applied before any handling.
@Component
public class MethodCallLoggingInterceptor {

    private static final Logger log = LoggerFactory.getLogger(MethodCallLoggingInterceptor.class);

    @Around("Pointcuts.methodCallLoggedAnnotatedMethods() || Pointcuts.allRepositoryMethods() || Pointcuts.allControllerAdviceClasses()")
    public Object getOperationInfo(ProceedingJoinPoint joinPoint) throws Throwable{

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = (authentication != null) ? authentication.getName() : "--ANONYMOUS--";

        StringBuilder message = new StringBuilder("Method call: ");
        Object result;
        try {
            try {
                message.append(joinPoint.getSignature().getDeclaringTypeName());
                message.append(".");
                message.append(joinPoint.getSignature().getName());
                message.append("| user: ").append(username);
                message.append("| args: ");
                    for (Object arg : joinPoint.getArgs()) {
                        message.append(String.valueOf(arg)).append(" ");
                    }
            } catch (Exception e) {
                log.error("| Unexpected exception within interceptor: ", e);
                throw e;
            }

            result = joinPoint.proceed();

        } catch (Throwable t) {
            message.append("| thrown exception: ").append(t.toString());
            log.error(message.toString(), t);
            throw t;
        }

        message.append("| returned: ").append(String.valueOf(result)).append(" ");

        log.info(message.toString());

        return result;

    }

}