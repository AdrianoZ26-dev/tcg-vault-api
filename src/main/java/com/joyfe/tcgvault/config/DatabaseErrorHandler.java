package com.joyfe.tcgvault.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.io.IOException;

// Los servicios ya comprueban las reglas. Esto es la última red: si MySQL rechaza algo
// (por ejemplo, dos peticiones a la vez con el mismo código), es un 409 y no un 500
@RestControllerAdvice
public class DatabaseErrorHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    public void handle(HttpServletResponse response) throws IOException {
        response.sendError(HttpServletResponse.SC_CONFLICT,
                "Esos datos ya existen, se están usando o son demasiado largos");
    }
}
