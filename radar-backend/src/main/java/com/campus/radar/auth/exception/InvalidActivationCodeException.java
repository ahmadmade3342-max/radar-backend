package com.campus.radar.auth.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidActivationCodeException extends RuntimeException {

    public InvalidActivationCodeException() {
        super("Code d'activation invalide ou expiré.");
    }
}