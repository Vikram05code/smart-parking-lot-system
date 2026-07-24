package com.smartparking.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Base runtime exception for all domain-specific parking errors.
 */
@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class SmartParkingException extends RuntimeException {

    public SmartParkingException(String message) {
        super(message);
    }

    public SmartParkingException(String message, Throwable cause) {
        super(message, cause);
    }
}
