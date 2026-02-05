package com.beprocces.auth.exceptions;


import com.beprocces.auth.handler.ExceptionResponse;

public class InactiveAccountException extends RuntimeException{

    private final ExceptionResponse response;

    public InactiveAccountException() {
        this.response = ExceptionResponse.builder()
                .businessErrorCode(1001)
                .businessErrorDescription("Le compte utilisateur est verrouillé.")
                .build();
    }

    public ExceptionResponse getResponse() {
        return response;
    }
}
