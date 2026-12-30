package com.bank.mini_bank.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record RecargaRequest(

        @NotNull(message = "El monto es requerido")
        @Positive(message = "El monto debe ser mayor a 0")
        BigDecimal monto
) {}
