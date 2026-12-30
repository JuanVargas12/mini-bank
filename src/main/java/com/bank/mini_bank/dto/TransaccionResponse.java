package com.bank.mini_bank.dto;

import com.bank.mini_bank.enums.Divisa;
import com.bank.mini_bank.enums.EstadoTransaccion;
import com.bank.mini_bank.enums.TipoTransaccion;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransaccionResponse(
        UUID id,
        TipoTransaccion tipo,
        BigDecimal monto,
        Divisa divisa,
        EstadoTransaccion estado,
        String contraparte,     // nombre del otro usuario (null en recargas PSE)
        LocalDateTime fecha
) {}
