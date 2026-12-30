package com.bank.mini_bank.dto;

import com.bank.mini_bank.enums.Divisa;

import java.math.BigDecimal;
import java.util.UUID;

public record CuentaResponse(
        UUID id,
        Divisa divisa,
        BigDecimal saldo
) {}
