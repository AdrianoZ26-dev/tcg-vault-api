package com.joyfe.tcgvault.exception;

// Excepción base del dominio: todas las nuestras heredan de ella y cada una pone su código con @ResponseStatus
public abstract class TcgVaultException extends RuntimeException {

    protected TcgVaultException(String message) {
        super(message);
    }
}
