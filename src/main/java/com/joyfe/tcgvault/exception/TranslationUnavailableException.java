package com.joyfe.tcgvault.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_GATEWAY)
public class TranslationUnavailableException extends TcgVaultException {

    public TranslationUnavailableException() {
        super("El traductor no está disponible o se ha acabado su cupo de hoy");
    }
}
