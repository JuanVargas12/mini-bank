package com.bank.mini_bank.service;

import com.bank.mini_bank.dto.RecargaRequest;
import com.bank.mini_bank.dto.TransaccionResponse;
import com.bank.mini_bank.entity.Cuenta;
import com.bank.mini_bank.entity.Transaccion;
import com.bank.mini_bank.enums.Divisa;
import com.bank.mini_bank.enums.EstadoTransaccion;
import com.bank.mini_bank.enums.TipoTransaccion;
import com.bank.mini_bank.exception.CuentaNoEncontradaException;
import com.bank.mini_bank.repository.CuentaRepository;
import com.bank.mini_bank.repository.TransaccionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RecargaService {

    private final CuentaRepository cuentaRepository;
    private final TransaccionRepository transaccionRepository;

    @Transactional
    public TransaccionResponse recargar(UUID usuarioId, RecargaRequest request) {
        Cuenta cuentaCop = cuentaRepository.findByUsuarioIdAndDivisa(usuarioId, Divisa.COP)
                .orElseThrow(() -> new CuentaNoEncontradaException("COP para usuario " + usuarioId));

        // PSE simulado — paso 6 reemplaza esto con integración real
        boolean pseAprueba = simularPse();

        EstadoTransaccion estado = pseAprueba ? EstadoTransaccion.COMPLETADA : EstadoTransaccion.RECHAZADA;

        if (pseAprueba) {
            cuentaCop.setSaldo(cuentaCop.getSaldo().add(request.monto()));
        }

        Transaccion transaccion = Transaccion.builder()
                .cuentaDestino(cuentaCop)
                .montoDestino(request.monto())
                .tasaUsada(BigDecimal.ONE)
                .tipo(TipoTransaccion.RECARGA)
                .estado(estado)
                .fecha(LocalDateTime.now())
                .build();

        transaccionRepository.save(transaccion);

        return new TransaccionResponse(
                transaccion.getId(),
                transaccion.getTipo(),
                request.monto(),
                Divisa.COP,
                transaccion.getEstado(),
                null,
                transaccion.getFecha()
        );
    }

    private boolean simularPse() {
        return true;
    }
}
