package com.bank.mini_bank.exception;

import org.springframework.http.HttpStatus;

public class AutorizacionRequeridaException extends NegocioException {

    public AutorizacionRequeridaException() {
        super("El menor de edad requiere autorización de un acudiente para realizar esta operación",
                HttpStatus.FORBIDDEN);
    }
}
