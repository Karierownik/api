package pl.lodz.p.it.ssbd2025.ssbd01.utils.validators;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = {LanguageValidator.class})
public @interface Language {
    String message() default "{invalid.language}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
