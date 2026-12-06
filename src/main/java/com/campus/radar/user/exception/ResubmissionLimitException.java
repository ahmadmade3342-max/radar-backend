package com.campus.radar.user.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.TOO_MANY_REQUESTS)
public class ResubmissionLimitException extends RuntimeException {

    public ResubmissionLimitException() {
        super("La limite de trois nouvelles demandes par jour est atteinte.");
    }
}
