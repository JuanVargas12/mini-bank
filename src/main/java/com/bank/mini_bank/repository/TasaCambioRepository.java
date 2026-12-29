package com.bank.mini_bank.repository;

import com.bank.mini_bank.entity.TasaCambio;
import com.bank.mini_bank.enums.Divisa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TasaCambioRepository extends JpaRepository<TasaCambio, UUID> {

    // La más reciente primero — el service toma el primer resultado
    Optional<TasaCambio> findFirstByDivisaOrigenAndDivisaDestinoOrderByFechaDesc(
            Divisa divisaOrigen,
            Divisa divisaDestino
    );
}
