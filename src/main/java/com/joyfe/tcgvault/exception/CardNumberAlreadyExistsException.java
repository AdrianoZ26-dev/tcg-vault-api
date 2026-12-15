package com.joyfe.tcgvault.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class CardNumberAlreadyExistsException extends TcgVaultException {

    public CardNumberAlreadyExistsException(int cardNumber) {
        super("Ya hay una carta con el número " + cardNumber + " en esa expansión");
    }
}
