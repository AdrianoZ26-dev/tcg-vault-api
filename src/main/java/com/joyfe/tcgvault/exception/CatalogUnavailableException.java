package com.joyfe.tcgvault.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_GATEWAY)
public class CatalogUnavailableException extends TcgVaultException {

    public CatalogUnavailableException(String message) {
        super(message);
    }
}
