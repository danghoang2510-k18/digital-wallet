package com.example.digital_wallet.common.validator.password;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
//Constraint là khai báo 1 lớp thực hiện validator với interface đã cấu hình này
@Constraint(
        validatedBy = {PasswordValidator.class}
)

public @interface PasswordConstranit {
    //    Messagae
    String message() default "Invalid password";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};


    String regexp() default "^(?=.*[^\\p{L}\\p{N}\\s]).+$";
}
