package com.bank.mini_bank.repository;

import com.bank.mini_bank.entity.Transaccion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface TransaccionRepository extends JpaRepository<Transaccion, UUID> {

    // Historial: todas las transacciones donde la cuenta aparece como origen O destino
    @Query("""
            SELECT t FROM Transaccion t
            WHERE t.cuentaOrigen.id = :cuentaId OR t.cuentaDestino.id = :cuentaId
            ORDER BY t.fecha DESC
            """)
    Page<Transaccion> findByCuentaId(@Param("cuentaId") UUID cuentaId, Pageable pageable);
}
