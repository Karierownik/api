package pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface BetterRetryable {

    int maxTries() default 2;

}
