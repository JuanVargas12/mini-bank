package com.bank.mini_bank.repository;

import com.bank.mini_bank.entity.Cuenta;
import com.bank.mini_bank.enums.Divisa;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CuentaRepository extends JpaRepository<Cuenta, UUID> {

    Optional<Cuenta> findByUsuarioIdAndDivisa(UUID usuarioId, Divisa divisa);

    List<Cuenta> findByUsuarioId(UUID usuarioId);

    // SELECT ... FOR UPDATE — bloquea la fila hasta que la transacción haga commit
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Cuenta c WHERE c.id = :id")
    Optional<Cuenta> findByIdForUpdate(@Param("id") UUID id);
}
