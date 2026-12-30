package com.bank.mini_bank.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AsistenteRequest(
        @NotBlank(message = "La pregunta no puede estar vacía")
        @Size(max = 500, message = "La pregunta no puede superar 500 caracteres")
        String pregunta
) {}
