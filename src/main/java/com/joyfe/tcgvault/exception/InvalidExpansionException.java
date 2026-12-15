package com.joyfe.tcgvault.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidExpansionException extends TcgVaultException {

    public InvalidExpansionException(String message) {
        super(message);
    }
}
