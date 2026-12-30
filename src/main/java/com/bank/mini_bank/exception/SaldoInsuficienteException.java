package com.bank.mini_bank.exception;

import org.springframework.http.HttpStatus;

public class SaldoInsuficienteException extends NegocioException {

    public SaldoInsuficienteException() {
        super("Saldo insuficiente para realizar la transferencia", HttpStatus.UNPROCESSABLE_ENTITY);
    }
}
