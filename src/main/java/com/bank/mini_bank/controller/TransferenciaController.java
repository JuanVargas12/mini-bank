package com.bank.mini_bank.controller;

import com.bank.mini_bank.dto.TransaccionResponse;
import com.bank.mini_bank.dto.TransferenciaRequest;
import com.bank.mini_bank.service.TransferenciaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transferencias")
@RequiredArgsConstructor
public class TransferenciaController {

    private final TransferenciaService transferenciaService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransaccionResponse transferir(@Valid @RequestBody TransferenciaRequest request,
                                           Authentication auth) {
        UUID usuarioId = (UUID) auth.getPrincipal();
        return transferenciaService.transferir(usuarioId, request);
    }
}
