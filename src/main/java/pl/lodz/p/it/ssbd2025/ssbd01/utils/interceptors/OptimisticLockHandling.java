package pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface OptimisticLockHandling {
}
