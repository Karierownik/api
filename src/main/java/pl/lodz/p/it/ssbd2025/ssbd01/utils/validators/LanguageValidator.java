package pl.lodz.p.it.ssbd2025.ssbd01.utils.validators;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

import java.util.Arrays;

public class LanguageValidator implements ConstraintValidator<Language, String> {


    @Override
    public void initialize(Language constraintAnnotation) {
        ConstraintValidator.super.initialize(constraintAnnotation);
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return Arrays.asList(ValidationConsts.LANGUAGE_NAME_ARRAY).contains(value);
    }
}
