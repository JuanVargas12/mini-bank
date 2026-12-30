package com.bank.mini_bank.exception;

import org.springframework.http.HttpStatus;

public class CredencialesInvalidasException extends NegocioException {

    public CredencialesInvalidasException() {
        super("Correo o contraseña incorrectos", HttpStatus.UNAUTHORIZED);
    }
}
