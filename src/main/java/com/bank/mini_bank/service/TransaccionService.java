package com.bank.mini_bank.service;

import com.bank.mini_bank.dto.TransaccionResponse;
import com.bank.mini_bank.enums.Divisa;
import com.bank.mini_bank.enums.TipoTransaccion;
import com.bank.mini_bank.exception.CuentaNoEncontradaException;
import com.bank.mini_bank.repository.CuentaRepository;
import com.bank.mini_bank.repository.TransaccionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransaccionService {

    private final TransaccionRepository transaccionRepository;
    private final CuentaRepository cuentaRepository;

    @Transactional(readOnly = true)
    public Page<TransaccionResponse> historial(UUID cuentaId, int pagina, int tamano) {
        // Verificar que la cuenta existe antes de buscar transacciones
        if (!cuentaRepository.existsById(cuentaId)) {
            throw new CuentaNoEncontradaException(cuentaId.toString());
        }

        Pageable pageable = PageRequest.of(pagina, tamano);

        return transaccionRepository.findByCuentaId(cuentaId, pageable)
                .map(t -> new TransaccionResponse(
                        t.getId(),
                        t.getTipo(),
                        t.getTipo() == TipoTransaccion.RECARGA ? t.getMontoDestino() : t.getMontoOrigen(),
                        t.getCuentaOrigen() != null ? t.getCuentaOrigen().getDivisa() : Divisa.COP,
                        t.getEstado(),
                        resolverContraparte(t),
                        t.getFecha()
                ));
    }

    private String resolverContraparte(com.bank.mini_bank.entity.Transaccion t) {
        if (t.getTipo() == TipoTransaccion.RECARGA) {
            return null;
        }
        var contraparte = t.getCuentaDestino().getUsuario();
        return contraparte.getNombre() + " " + contraparte.getApellido();
    }
}
