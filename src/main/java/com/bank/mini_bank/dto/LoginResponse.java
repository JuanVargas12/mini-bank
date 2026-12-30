package com.bank.mini_bank.dto;

public record LoginResponse(
        String token,
        String tipo,
        long expiraEnSegundos
) {}
