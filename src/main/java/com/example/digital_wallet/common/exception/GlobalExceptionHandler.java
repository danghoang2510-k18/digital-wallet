package com.example.digital_wallet.common.exception;


import com.example.digital_wallet.common.response.ApiResponse;
import com.example.digital_wallet.common.validator.password.PasswordConstranit;
import jakarta.validation.ConstraintViolation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.nio.file.AccessDeniedException;
import java.util.Map;
import java.util.Objects;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {



    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiResponse> handlingAppException(AppException appException)
    {
        ErrorCode errorCode = appException.getErrorCode();

        ApiResponse apiResponse = ApiResponse.builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .build();

        return ResponseEntity.status(errorCode.getHttpStatus())
                .body(apiResponse);
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse> handlingAcessDenied(MethodArgumentNotValidException exception)
    {
        String messageError = exception.getFieldError().getDefaultMessage();
        ErrorCode errorCode = ErrorCode.valueOf(messageError);

        Map<String,Object> attributes;
        var constraintViolation = exception.getBindingResult()
                .getAllErrors().getFirst().unwrap(ConstraintViolation.class);

        attributes = constraintViolation.getConstraintDescriptor().getAttributes();

        log.info(attributes.toString());

        ApiResponse apiResponse = ApiResponse.builder()
                .code(errorCode.getCode())
                .message(Objects.nonNull(attributes)
                        ? mapAttributes(errorCode.getMessage(),attributes)
                        : errorCode.getMessage()
                )
                .build();

        return ResponseEntity.status(errorCode.getHttpStatus())
                .body(apiResponse);
    }

//    private String mapAttributes(String message , Map<String,Object> attributes)
//    {
//        String minValue;
//        minValue = attributes.get(MIN_ATTRIBUTE).toString();
//
//
//        return message.replace("{"+ MIN_ATTRIBUTE + "}", minValue);
//    }

    private String mapAttributes(
            String message,
            Map<String, Object> attributes
    ) {
        for (var entry : attributes.entrySet()) {
            String placeholder = "{" + entry.getKey() + "}";

            message = message.replace(
                    placeholder,
                    String.valueOf(entry.getValue())
            );
        }

        return message;
    }


    @ExceptionHandler({
            AccessDeniedException.class,
            AuthorizationDeniedException.class
    })
    public ResponseEntity<ApiResponse> handlingAcessDenied(Exception exception)
    {
        ErrorCode errorCode = ErrorCode.UNAUTHORIZED;

        ApiResponse apiResponse = ApiResponse.builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .build();

        return ResponseEntity.status(errorCode.getHttpStatus())
                .body(apiResponse);
    }



    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ApiResponse<Void>> handleOptimisticLock(
            ObjectOptimisticLockingFailureException exception
    ) {

        ErrorCode errorCode = ErrorCode.OPTIMISTIC_LOCK_CONFLICT;

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(
                        ApiResponse.<Void>builder()
                                .code(errorCode.getCode())
                                .message(errorCode.getMessage())
                                .build()
                );
    }
}
