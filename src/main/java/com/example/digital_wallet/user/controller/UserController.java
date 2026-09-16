package com.example.digital_wallet.user.controller;


import com.example.digital_wallet.common.response.ApiResponse;
import com.example.digital_wallet.user.dto.request.RegisterRequest;
import com.example.digital_wallet.user.dto.request.UserUpdatePassword;
import com.example.digital_wallet.user.dto.request.UserUpdateRequest;
import com.example.digital_wallet.user.dto.response.UserResponse;
import com.example.digital_wallet.user.mapper.UserMapper;
import com.example.digital_wallet.user.service.UserService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class UserController {

    UserService userService;
    UserMapper userMapper;

    @PostMapping("/register")
    public ApiResponse<UserResponse> register(@RequestBody @Valid RegisterRequest request)
    {
        return ApiResponse.<UserResponse>builder()
                .code(1000)
                .message("User registered susscess")
                .result(userService.register(request))
                .build();
    }

    @GetMapping("/getUsers")
    ApiResponse<List<UserResponse>> getUsers()
    {

        return ApiResponse.<List<UserResponse>>builder()
                .result(userService.getUsers())
                .build();
    }

    @GetMapping("/{userId}")
    ApiResponse<UserResponse> getUser(@PathVariable UUID userId)
    {
        var result = userService.getUser(userId);
        return ApiResponse.<UserResponse>builder()
                .result(userMapper.toUserResponse(result))
                .build();

    }

    @GetMapping("/myInfo")
    ApiResponse<UserResponse> getMyInfo()
    {

        return
                ApiResponse.<UserResponse>builder()
                        .result(userService.getMyInfo())
                        .build();

    }

    @PutMapping("/update-user")
    ApiResponse<UserResponse> updateUser(@RequestBody @Valid UserUpdateRequest request)
    {
        return ApiResponse.<UserResponse>builder()
                .result(userService.updateUser(request))
                .build();


    }
    @PutMapping("/update-password")
    ApiResponse<Void> updatePassWordUser(@RequestBody UserUpdatePassword request)
    {
        var result = userService.updatePassword(request);
        return ApiResponse.<Void>builder()
                .message(result)
                .build();


    }


    @DeleteMapping("/{userId}")
    ApiResponse<String> deleteUser(@PathVariable UUID userId)
    {
        return
                ApiResponse.<String>builder()
                        .result(userService.deleteUser(userId))
                        .build();
    }
}
