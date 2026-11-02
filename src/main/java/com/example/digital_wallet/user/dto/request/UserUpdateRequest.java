package com.example.digital_wallet.user.dto.request;

import com.example.digital_wallet.common.validator.password.PasswordConstranit;
import com.example.digital_wallet.common.validator.username.UsernameConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.util.List;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateRequest {

    @NotNull
    @Size(min = 6,message = "USERNAME_INVALID")
    @UsernameConstraint(message = "USERNAME_FORMAT_INVALID")
    String username;

    @Size(min = 5)
    @PasswordConstranit(message = "PASSWORD_FORMAT_INVALID")
    String password;

    String email;

    LocalDate dob;

    List<String> roles;
}
