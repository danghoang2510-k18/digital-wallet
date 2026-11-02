package com.example.digital_wallet.auth.dto.request;


import com.example.digital_wallet.common.validator.username.UsernameConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoginRequest {
    @NotNull
    @Size(min = 6,message = "USERNAME_INVALID")
    @UsernameConstraint(message = "USERNAME_FORMAT_INVALID")
    String username;

    @Size(min = 5 , message = "PASSWORD_INVALID")
    String password;
}
