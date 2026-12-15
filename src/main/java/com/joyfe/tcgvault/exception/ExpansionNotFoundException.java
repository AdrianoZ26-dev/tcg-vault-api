package com.joyfe.tcgvault.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ExpansionNotFoundException extends TcgVaultException {

    public ExpansionNotFoundException(Long id) {
        super("No existe la expansión con id " + id);
    }
}
