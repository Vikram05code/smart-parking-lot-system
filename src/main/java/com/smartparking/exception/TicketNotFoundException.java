package com.smartparking.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a ticket lookup fails.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class TicketNotFoundException extends SmartParkingException {

    public TicketNotFoundException(String identifier) {
        super(String.format("No active parking ticket found for identifier: '%s'", identifier));
    }
}
