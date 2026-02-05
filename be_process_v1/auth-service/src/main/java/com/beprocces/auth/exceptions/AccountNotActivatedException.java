package com.beprocces.auth.exceptions;

import com.beprocces.auth.handler.ExceptionResponse;

public class AccountNotActivatedException  extends RuntimeException {
    private final ExceptionResponse response;

    public AccountNotActivatedException() {
        this.response = ExceptionResponse.builder()
                .businessErrorCode(1001)
                .businessErrorDescription("Le compte n'est pas activé. Veuillez vérifier votre e-mail.")
                .build();
    }

    public ExceptionResponse getResponse() {
        return response;
    }
}