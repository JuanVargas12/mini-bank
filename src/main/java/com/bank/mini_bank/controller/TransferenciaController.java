package com.bank.mini_bank.controller;

import com.bank.mini_bank.dto.TransaccionResponse;
import com.bank.mini_bank.dto.TransferenciaRequest;
import com.bank.mini_bank.service.TransferenciaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transferencias")
@RequiredArgsConstructor
public class TransferenciaController {

    private final TransferenciaService transferenciaService;

    // TODO paso 5: reemplazar @RequestParam usuarioId por extracción del JWT
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransaccionResponse transferir(@RequestParam UUID usuarioId,
                                           @Valid @RequestBody TransferenciaRequest request) {
        return transferenciaService.transferir(usuarioId, request);
    }
}
