package com.bank.mini_bank.service;

import com.bank.mini_bank.enums.Divisa;
import com.bank.mini_bank.exception.TasaCambioNoDisponibleException;
import com.bank.mini_bank.repository.TasaCambioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class TasaCambioService {

    private final TasaCambioRepository tasaCambioRepository;

    public BigDecimal obtenerTasa(Divisa origen, Divisa destino) {
        if (origen == destino) {
            return BigDecimal.ONE;
        }
        return tasaCambioRepository
                .findFirstByDivisaOrigenAndDivisaDestinoOrderByFechaDesc(origen, destino)
                .map(t -> t.getTasa())
                .orElseThrow(() -> new TasaCambioNoDisponibleException(origen, destino));
    }
}
