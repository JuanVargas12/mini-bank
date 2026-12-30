package com.bank.mini_bank.exception;

import org.springframework.http.HttpStatus;

public class CuentaNoEncontradaException extends NegocioException {

    public CuentaNoEncontradaException(String detalle) {
        super("Cuenta no encontrada: " + detalle, HttpStatus.NOT_FOUND);
    }
}
