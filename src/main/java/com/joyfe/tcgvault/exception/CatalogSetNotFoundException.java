package com.joyfe.tcgvault.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class CatalogSetNotFoundException extends TcgVaultException {

    public CatalogSetNotFoundException() {
        super("Esa colección no existe en la API externa");
    }
}
