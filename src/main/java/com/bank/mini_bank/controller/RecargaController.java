package com.bank.mini_bank.controller;

import com.bank.mini_bank.dto.RecargaRequest;
import com.bank.mini_bank.dto.TransaccionResponse;
import com.bank.mini_bank.service.RecargaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/recargas")
@RequiredArgsConstructor
public class RecargaController {

    private final RecargaService recargaService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransaccionResponse recargar(@Valid @RequestBody RecargaRequest request,
                                         Authentication auth) {
        UUID usuarioId = (UUID) auth.getPrincipal();
        return recargaService.recargar(usuarioId, request);
    }
}
