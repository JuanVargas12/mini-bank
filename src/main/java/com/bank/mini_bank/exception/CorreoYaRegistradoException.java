package com.bank.mini_bank.exception;

import org.springframework.http.HttpStatus;

public class CorreoYaRegistradoException extends NegocioException {

    public CorreoYaRegistradoException(String correo) {
        super("El correo ya está registrado: " + correo, HttpStatus.CONFLICT);
    }
}
