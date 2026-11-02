package com.example.digital_wallet.auth.service;


import com.example.digital_wallet.auth.dto.request.ExchangeTokenRequest;
import com.example.digital_wallet.auth.dto.request.IntrospectRequest;
import com.example.digital_wallet.auth.dto.request.LoginRequest;
import com.example.digital_wallet.auth.dto.response.AuthenticationResponse;
import com.example.digital_wallet.auth.dto.response.IntrospectResponse;
import com.example.digital_wallet.auth.dto.response.OutboundUserResponse;
import com.example.digital_wallet.auth.dto.response.TokenPair;
import com.example.digital_wallet.auth.repository.OutboundIdentityClient;
import com.example.digital_wallet.auth.repository.OutboundUserClient;
import com.example.digital_wallet.common.exception.AppException;
import com.example.digital_wallet.common.exception.ErrorCode;
import com.example.digital_wallet.redis.service.RefreshTokenCookieService;
import com.example.digital_wallet.redis.service.RefreshTokenRedisService;
import com.example.digital_wallet.user.entity.Role;
import com.example.digital_wallet.user.entity.User;
import com.example.digital_wallet.user.entity.UserStatus;
import com.example.digital_wallet.user.repository.RoleRepository;
import com.example.digital_wallet.user.repository.UserRepository;
import com.example.digital_wallet.user.service.UserService;
import com.example.digital_wallet.wallet.entity.Wallet;
import com.example.digital_wallet.wallet.entity.WalletStatus;
import com.example.digital_wallet.wallet.repository.WalletRepository;
import com.nimbusds.jose.*;
import com.nimbusds.jwt.SignedJWT;
import jakarta.servlet.http.Cookie;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.util.WebUtils;

import java.math.BigDecimal;
import java.text.ParseException;
import java.time.Duration;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
@Slf4j
public class AuthenticationService {



    @Value("${jwt.token.access-time}")
    @NonFinal
    long accessToken;

    @Value("${jwt.token.refresh-time}")
    @NonFinal
    long refreshToken;

    @Value("${outbound.identity.client-id}")
    @NonFinal
    String clientId;

    @Value("${outbound.identity.client-secret}")
    @NonFinal
    String clientSecret;

    @Value("${outbound.identity.redirect-uri}")
    @NonFinal
    String redirectUri;

    protected final String grantType="authorization_code";

    UserRepository userRepository;

    PasswordEncoder passwordEncoder;

    JwtService jwtService;

    RefreshTokenRedisService tokenRedisService;

    RefreshTokenCookieService refreshTokenCookieService;

    UserService userService;

    OutboundIdentityClient outboundIdentityClient;

    OutboundUserClient outboundUserClient;

    RoleRepository roleRepository;









    public IntrospectResponse introspectResponse(IntrospectRequest request) throws ParseException, JOSEException {
        String token = request.getToken();


        boolean isValid = true;
        try {
            jwtService.verifyToken(token);
        }
        catch (AppException e)
        {
            isValid = false;
        }



        return IntrospectResponse.builder()
                .valid(isValid)
                .build();

    }



    public AuthenticationResponse outboundAuthenticate(String code,HttpServletResponse httpResponse) throws ParseException, JOSEException {
        var response = outboundIdentityClient.exchangeToken(ExchangeTokenRequest.builder()
                        .code(code)
                        .clientId(clientId)
                        .clientSecret(clientSecret)
                        .redirectUri(redirectUri)
                        .grantType(grantType)
                .build());




        OutboundUserResponse userInfo = outboundUserClient.getUserInfo("json",response.getAccessToken());

        log.info("User INFO: "+userInfo.getEmail());

        Set<Role> roles = new HashSet<>();
        Role role = roleRepository.findById("CUSTOMER")
                .orElseThrow(()-> new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION));

        roles.add(role);

        User user = userRepository.findByEmail(userInfo.getEmail()).orElseGet(
                () -> {
                    User userCreated=userService.createUser(User.builder()
                            .username(userInfo.getEmail())
                            .email(userInfo.getEmail())
                            .status(UserStatus.ACTIVE)
                            .roles(roles)
                            .build());


                    return userCreated;
                }



        );


//        return AuthenticationResponse.builder()
//                .accessToken(response.getAccessToken())
//                .expireTime(response.getExpiresIn())
//                .build();

        return issueTokens(user,httpResponse);
    }

    public AuthenticationResponse authentication(LoginRequest request,
                                                 HttpServletResponse response
                                                 ) throws ParseException, JOSEException {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() ->new AppException(ErrorCode.USER_NOT_EXISTED));


        if(!passwordEncoder.matches(request.getPassword(), user.getPassword()))
        {

            throw new AppException(ErrorCode.PASSWORD_INCORRECT);
        }
        return issueTokens(user,response);
    }

    public AuthenticationResponse handleRefreshToken(HttpServletRequest request,
                                                     HttpServletResponse response) throws ParseException, JOSEException {
        Cookie refreshCookie = WebUtils.getCookie(
                request,
                "refresh_token"
        );

        if (refreshCookie == null) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        String refreshToken = refreshCookie.getValue();

        SignedJWT signedJWT = jwtService.verifyToken(refreshToken);

        String tokenType =
                signedJWT.getJWTClaimsSet()
                        .getStringClaim("type");

        if (!"refresh".equals(tokenType)) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
        String jwtId = signedJWT.getJWTClaimsSet().getJWTID();

        String username = signedJWT.getJWTClaimsSet().getSubject();

        User user = userService.getUserByUserName(username);

        if(!tokenRedisService.exists(jwtId))
        {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        log.warn("Handle refresh token");

        tokenRedisService.revoke(jwtId);


        return issueTokens(user,response);


    }

    public AuthenticationResponse issueTokens(User user , HttpServletResponse response) throws ParseException, JOSEException {
        TokenPair tokens = jwtService.generateTokens(user);

        String refreshJti =
                jwtService.extractJti(tokens.getRefreshToken());
        log.info("Refresh token:"+tokens.getRefreshToken());

        tokenRedisService.save(
                refreshJti,
                user.getId(),
                Duration.ofDays(refreshToken)
        );

        refreshTokenCookieService.set(response,tokens.getRefreshToken(),refreshToken);

        return AuthenticationResponse.builder()
                .accessToken(tokens.getAccessToken())
                .expireTime(accessToken)
                .build();
    }

    public void handleLogout(HttpServletResponse response, HttpServletRequest request) throws ParseException, JOSEException {
        Cookie refreshCookie = WebUtils.getCookie(
                request,
                "refresh_token"
        );

        if (refreshCookie == null) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        String refreshToken = refreshCookie.getValue();

        SignedJWT signedJWT = jwtService.verifyToken(refreshToken);

        String tokenType =
                signedJWT.getJWTClaimsSet()
                        .getStringClaim("type");

        if (!"refresh".equals(tokenType)) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
        String jwtId = signedJWT.getJWTClaimsSet().getJWTID();


        if(!tokenRedisService.exists(jwtId))
        {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        tokenRedisService.revoke(jwtId);

        refreshTokenCookieService.clear(response);

    }
}
