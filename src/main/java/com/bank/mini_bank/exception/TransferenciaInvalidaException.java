package com.bank.mini_bank.exception;

import org.springframework.http.HttpStatus;

public class TransferenciaInvalidaException extends NegocioException {

    public TransferenciaInvalidaException(String motivo) {
        super("Transferencia inválida: " + motivo, HttpStatus.BAD_REQUEST);
    }
}
