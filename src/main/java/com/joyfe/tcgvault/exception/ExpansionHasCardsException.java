package com.joyfe.tcgvault.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class ExpansionHasCardsException extends TcgVaultException {

    public ExpansionHasCardsException(Long id) {
        super("No se puede borrar la expansión " + id + " porque tiene cartas");
    }
}
