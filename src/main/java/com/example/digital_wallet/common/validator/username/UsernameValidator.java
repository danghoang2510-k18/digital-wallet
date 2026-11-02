package com.example.digital_wallet.common.validator.username;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Objects;
import java.util.regex.Pattern;

public class UsernameValidator implements ConstraintValidator<UsernameConstraint, String> {

    private Pattern pattern;

    @Override
    public void initialize(UsernameConstraint constraintAnnotation) {
        ConstraintValidator.super.initialize(constraintAnnotation);
        ConstraintValidator.super.initialize(constraintAnnotation);
        pattern = Pattern.compile(constraintAnnotation.regexp());
    }

    @Override
    public boolean isValid(String username, ConstraintValidatorContext context) {
        if (Objects.isNull(username))
            return true;

        return pattern.matcher(username).matches();
    }
}
