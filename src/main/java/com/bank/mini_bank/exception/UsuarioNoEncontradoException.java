package com.bank.mini_bank.exception;

import org.springframework.http.HttpStatus;

public class UsuarioNoEncontradoException extends NegocioException {

    public UsuarioNoEncontradoException(String correo) {
        super("Usuario no encontrado con correo: " + correo, HttpStatus.NOT_FOUND);
    }
}
