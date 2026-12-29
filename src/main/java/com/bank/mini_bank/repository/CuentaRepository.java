package com.bank.mini_bank.repository;

import com.bank.mini_bank.entity.Cuenta;
import com.bank.mini_bank.enums.Divisa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CuentaRepository extends JpaRepository<Cuenta, UUID> {

    Optional<Cuenta> findByUsuarioIdAndDivisa(UUID usuarioId, Divisa divisa);

    List<Cuenta> findByUsuarioId(UUID usuarioId);
}
