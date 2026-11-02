package com.example.digital_wallet.wallet;


import com.example.digital_wallet.common.exception.AppException;
import com.example.digital_wallet.common.exception.ErrorCode;
import com.example.digital_wallet.wallet.entity.Wallet;
import com.example.digital_wallet.wallet.entity.WalletStatus;
import com.example.digital_wallet.wallet.repository.WalletRepository;
import com.example.digital_wallet.wallet.service.WalletService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
public class WalletServiceTest {

    @Autowired
    MockMvc mockMvc;

    @InjectMocks
    private WalletService walletService;

    @MockitoBean
    WalletRepository walletRepository;

    private Wallet wallet;

    @BeforeEach
    void init()
    {
        wallet = Wallet.builder()
                .balance(new BigDecimal("1000000.00"))
                .currency("VND")
                .status(WalletStatus.ACTIVE)
                .build();
    }


    @Test
    void debit_shouldDecreaseBalance_whenBalanceIsEnough()
    {
        // Given
        BigDecimal amount = new BigDecimal("20000.00");

        // When
        BigDecimal result =
                walletService.debit(wallet, amount);

        // Then
        assertEquals(
                new BigDecimal("980000.00"),
                result
        );

        assertEquals(
                new BigDecimal("980000.00"),
                wallet.getBalance()
        );
    }

    @Test
    void debit_shouldThrowException_whenBalanceIsInsufficient(){
        BigDecimal amount = new BigDecimal("1500000.00");

        AppException exception = assertThrows(
                AppException.class,
                () -> walletService.debit(wallet,amount)
        );

        assertEquals(
                ErrorCode.INSUFFICIENT_BALANCE,
                exception.getErrorCode()
        );


    }


    @Test
    void credit_shouldIncreaseBalance_whenWalletIsActive() {

        // Given
        BigDecimal amount = new BigDecimal("300000.00");

        // When
        BigDecimal result =
                walletService.credit(wallet, amount);

        // Then
        assertEquals(
                new BigDecimal("1300000.00"),
                result
        );

        assertEquals(
                new BigDecimal("1300000.00"),
                wallet.getBalance()
        );
    }

}
