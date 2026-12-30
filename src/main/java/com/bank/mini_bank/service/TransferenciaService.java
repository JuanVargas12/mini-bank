package com.bank.mini_bank.service;

import com.bank.mini_bank.dto.TransaccionResponse;
import com.bank.mini_bank.dto.TransferenciaRequest;
import com.bank.mini_bank.entity.Cuenta;
import com.bank.mini_bank.entity.Transaccion;
import com.bank.mini_bank.enums.EstadoTransaccion;
import com.bank.mini_bank.enums.TipoTransaccion;
import com.bank.mini_bank.exception.CuentaNoEncontradaException;
import com.bank.mini_bank.exception.SaldoInsuficienteException;
import com.bank.mini_bank.exception.TransferenciaInvalidaException;
import com.bank.mini_bank.repository.CuentaRepository;
import com.bank.mini_bank.repository.TransaccionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransferenciaService {

    private final CuentaRepository cuentaRepository;
    private final TransaccionRepository transaccionRepository;
    private final TasaCambioService tasaCambioService;

    @Transactional
    public TransaccionResponse transferir(UUID usuarioId, TransferenciaRequest request) {
        // Bloquear ambas cuentas en orden consistente (UUID menor primero) para evitar deadlock:
        // Sin esto: T1 bloquea A→B, T2 bloquea B→A simultáneamente → deadlock
        Cuenta origen, destino;
        if (request.cuentaOrigenId().compareTo(request.cuentaDestinoId()) <= 0) {
            origen = cuentaRepository.findByIdForUpdate(request.cuentaOrigenId())
                    .orElseThrow(() -> new CuentaNoEncontradaException(request.cuentaOrigenId().toString()));
            destino = cuentaRepository.findByIdForUpdate(request.cuentaDestinoId())
                    .orElseThrow(() -> new CuentaNoEncontradaException(request.cuentaDestinoId().toString()));
        } else {
            destino = cuentaRepository.findByIdForUpdate(request.cuentaDestinoId())
                    .orElseThrow(() -> new CuentaNoEncontradaException(request.cuentaDestinoId().toString()));
            origen = cuentaRepository.findByIdForUpdate(request.cuentaOrigenId())
                    .orElseThrow(() -> new CuentaNoEncontradaException(request.cuentaOrigenId().toString()));
        }

        if (!origen.getUsuario().getId().equals(usuarioId)) {
            throw new TransferenciaInvalidaException("la cuenta origen no pertenece al usuario autenticado");
        }

        if (origen.getId().equals(destino.getId())) {
            throw new TransferenciaInvalidaException("la cuenta origen y destino no pueden ser la misma");
        }

        if (origen.getSaldo().compareTo(request.monto()) < 0) {
            throw new SaldoInsuficienteException();
        }

        BigDecimal tasa = tasaCambioService.obtenerTasa(origen.getDivisa(), destino.getDivisa());
        BigDecimal montoDestino = request.monto().multiply(tasa).setScale(4, RoundingMode.HALF_UP);

        // Débito y crédito ocurren juntos o no ocurren (@Transactional)
        origen.setSaldo(origen.getSaldo().subtract(request.monto()));
        destino.setSaldo(destino.getSaldo().add(montoDestino));

        Transaccion transaccion = Transaccion.builder()
                .cuentaOrigen(origen)
                .cuentaDestino(destino)
                .montoOrigen(request.monto())
                .montoDestino(montoDestino)
                .tasaUsada(tasa)
                .tipo(TipoTransaccion.TRANSFERENCIA)
                .estado(EstadoTransaccion.COMPLETADA)
                .fecha(LocalDateTime.now())
                .build();

        transaccionRepository.save(transaccion);

        String contraparte = destino.getUsuario().getNombre() + " " + destino.getUsuario().getApellido();

        return new TransaccionResponse(
                transaccion.getId(),
                transaccion.getTipo(),
                request.monto(),
                origen.getDivisa(),
                transaccion.getEstado(),
                contraparte,
                transaccion.getFecha()
        );
    }
}
