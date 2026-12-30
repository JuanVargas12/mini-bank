package com.bank.mini_bank.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record RegistroRequest(

        @NotBlank(message = "El nombre es requerido")
        String nombre,

        @NotBlank(message = "El apellido es requerido")
        String apellido,

        @NotNull(message = "La fecha de nacimiento es requerida")
        @Past(message = "La fecha de nacimiento debe estar en el pasado")
        LocalDate fechaNacimiento,

        @NotBlank(message = "El correo es requerido")
        @Email(message = "Formato de correo inválido")
        String correo,

        @NotBlank(message = "La contraseña es requerida")
        @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
        String contrasena,

        // Opcional — ruta o URL de la foto del documento
        String fotoDocumento
) {}
