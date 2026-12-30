package com.bank.mini_bank.dto;

import java.util.List;
import java.util.UUID;

public record UsuarioResponse(
        UUID id,
        String nombre,
        String apellido,
        String correo,
        List<CuentaResponse> cuentas
) {}
