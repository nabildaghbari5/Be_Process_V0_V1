package com.beprocces.auth.handler;

import com.beprocces.auth.exceptions.AccountNotActivatedException;
import com.beprocces.auth.exceptions.InactiveAccountException;
import com.beprocces.auth.exceptions.RoleWithUsersException;
import jakarta.mail.MessagingException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashSet;
import java.util.Set;

import static com.beprocces.auth.handler.BusinessErrorCode.*;
import static org.springframework.http.HttpStatus.*;

/**
 * l'annotation @RestControllerAdvice est utilisée pour gérer globalement les exceptions dans les contrôleurs REST.
 * Elle permet de centraliser et de traiter les exceptions dans une application Spring Boot de manière cohérente.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {


    @ExceptionHandler(InactiveAccountException.class)
    public ResponseEntity<ExceptionResponse> handleAccountNotActivated(InactiveAccountException ex) {
        return ResponseEntity.
                status(HttpStatus.FORBIDDEN).
                body(ex.getResponse());
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ExceptionResponse> handleException(DisabledException exp) {
        return ResponseEntity
                .status(UNAUTHORIZED)
                .body(
                        ExceptionResponse.builder()
                                .businessErrorCode(ACCOUNT_DISABLED.getCode())
                                .businessErrorDescription(ACCOUNT_DISABLED.getDescription())
                                .error(exp.getMessage())
                                .build()
                );
    }

    @ExceptionHandler(LockedException.class)
    public ResponseEntity<ExceptionResponse> handleException(LockedException exp) {
    return ResponseEntity
            .status(UNAUTHORIZED)
            .body(
                 ExceptionResponse.builder()
                         .businessErrorCode(ACCOUNT_LOCKED.getCode())
                         .businessErrorDescription(ACCOUNT_LOCKED.getDescription())
                         .error(exp.getMessage())
                         .build()
            );
    }


    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ExceptionResponse> handleException(BadCredentialsException exp) {
        return ResponseEntity
                .status(UNAUTHORIZED)
                .body(
                        ExceptionResponse.builder()
                                .businessErrorCode(BAD_CREDENTIALS.getCode())
                                .businessErrorDescription(BAD_CREDENTIALS.getDescription())
                                .error(BAD_CREDENTIALS.getDescription())
                                .build()
                );
    }

    @ExceptionHandler(MessagingException.class)
    public ResponseEntity<ExceptionResponse> handleException(MessagingException exp) {
        return ResponseEntity
                .status(INTERNAL_SERVER_ERROR)
                .body(
                        ExceptionResponse.builder()
                                .error(exp.getMessage())
                                .build()
                );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ExceptionResponse> handleException(MethodArgumentNotValidException exp) {
        Set<String> errors = new HashSet<>();
        exp.getBindingResult().getAllErrors()
                .forEach(error -> {
                     var errorMessage = error.getDefaultMessage();
                     errors.add(errorMessage);
                });
        return ResponseEntity
                .status(BAD_REQUEST)
                .body(
                        ExceptionResponse.builder()
                                .validationErrors(errors)
                                .build()
                );
    }

    @ExceptionHandler(RoleWithUsersException.class)
    public ResponseEntity<ExceptionResponse> handleRoleWithUsersException(RoleWithUsersException exp) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST) // Ou BAD_REQUEST
                .body(
                        ExceptionResponse.builder()
                                .businessErrorCode(BusinessErrorCode.ROLE_HAS_USERS.getCode())
                                .businessErrorDescription(BusinessErrorCode.ROLE_HAS_USERS.getDescription())
                                .error(exp.getMessage())
                                .build()
                );
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<ExceptionResponse> handleException(Exception exp) {
      //exp.printStackTrace();
        return ResponseEntity
                .status(INTERNAL_SERVER_ERROR)
                .body(
                        ExceptionResponse.builder()
                                .businessErrorDescription("Internal error , contact the admin")
                                .error(exp.getMessage())
                                .build()
                );
    }


}
