package com.joyfe.tcgvault.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class UsernameAlreadyExistsException extends TcgVaultException {

    public UsernameAlreadyExistsException(String username) {
        super("Ya existe un usuario llamado " + username);
    }
}
