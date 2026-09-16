package com.example.digital_wallet.user.dto.response;


import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
@Builder
public class UserResponse
{

    String username;
    String email;
    String status;
    Boolean noPassword;
    WalletResponse walletResponse;
}
