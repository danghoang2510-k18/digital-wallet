package com.example.digital_wallet.common.validator.password;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Objects;
import java.util.regex.Pattern;

public class PasswordValidator implements ConstraintValidator<PasswordConstranit,String> {
    private Pattern pattern;

    @Override
    public void initialize(PasswordConstranit constraintAnnotation) {
        ConstraintValidator.super.initialize(constraintAnnotation);
        pattern = Pattern.compile(constraintAnnotation.regexp());
    }

    @Override
    public boolean isValid(String s, ConstraintValidatorContext constraintValidatorContext) {
        if(Objects.isNull(s))
            return true;

        return pattern.matcher(s).matches();
    }
}
