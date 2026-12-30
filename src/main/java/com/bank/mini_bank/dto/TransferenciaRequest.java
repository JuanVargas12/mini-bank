package com.bank.mini_bank.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record TransferenciaRequest(

        @NotNull(message = "La cuenta origen es requerida")
        UUID cuentaOrigenId,

        @NotNull(message = "La cuenta destino es requerida")
        UUID cuentaDestinoId,

        @NotNull(message = "El monto es requerido")
        @Positive(message = "El monto debe ser mayor a 0")
        BigDecimal monto
) {}
