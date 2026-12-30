package com.bank.mini_bank.service;

import com.bank.mini_bank.dto.CuentaResponse;
import com.bank.mini_bank.entity.Cuenta;
import com.bank.mini_bank.exception.CuentaNoEncontradaException;
import com.bank.mini_bank.repository.CuentaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CuentaService {

    private final CuentaRepository cuentaRepository;

    @Transactional(readOnly = true)
    public List<CuentaResponse> listar(UUID usuarioId) {
        return cuentaRepository.findByUsuarioId(usuarioId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CuentaResponse buscarPorId(UUID cuentaId, UUID usuarioId) {
        Cuenta cuenta = cuentaRepository.findById(cuentaId)
                .orElseThrow(() -> new CuentaNoEncontradaException(cuentaId.toString()));

        // Si la cuenta no pertenece al usuario, responder 404 (no revelar que existe)
        if (!cuenta.getUsuario().getId().equals(usuarioId)) {
            throw new CuentaNoEncontradaException(cuentaId.toString());
        }

        return toResponse(cuenta);
    }

    private CuentaResponse toResponse(Cuenta cuenta) {
        return new CuentaResponse(cuenta.getId(), cuenta.getDivisa(), cuenta.getSaldo());
    }
}
