package com.bank.mini_bank.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(

        @NotBlank(message = "El correo es requerido")
        @Email(message = "Formato de correo inválido")
        String correo,

        @NotBlank(message = "La contraseña es requerida")
        String contrasena
) {}
