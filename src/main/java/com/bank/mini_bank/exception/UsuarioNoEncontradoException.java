package com.bank.mini_bank.exception;

import org.springframework.http.HttpStatus;

public class UsuarioNoEncontradoException extends NegocioException {

    public UsuarioNoEncontradoException(String detalle) {
        super("Usuario no encontrado: " + detalle, HttpStatus.NOT_FOUND);
    }
}
