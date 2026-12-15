package com.joyfe.tcgvault.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class OwnAccountException extends TcgVaultException {

    public OwnAccountException() {
        super("No puedes cambiar tu propio rol ni borrar tu cuenta");
    }
}
