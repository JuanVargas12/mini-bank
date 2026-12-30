package com.bank.mini_bank.exception;

import com.bank.mini_bank.enums.Divisa;
import org.springframework.http.HttpStatus;

public class TasaCambioNoDisponibleException extends NegocioException {

    public TasaCambioNoDisponibleException(Divisa origen, Divisa destino) {
        super("No hay tasa de cambio disponible para " + origen + " → " + destino,
                HttpStatus.SERVICE_UNAVAILABLE);
    }
}
