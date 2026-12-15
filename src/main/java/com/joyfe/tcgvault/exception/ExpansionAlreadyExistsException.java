package com.joyfe.tcgvault.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class ExpansionAlreadyExistsException extends TcgVaultException {

    public ExpansionAlreadyExistsException(String code) {
        super("Ya existe una expansión con el código " + code);
    }
}
