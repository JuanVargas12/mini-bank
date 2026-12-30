package com.bank.mini_bank.controller;

import com.bank.mini_bank.dto.RecargaRequest;
import com.bank.mini_bank.dto.TransaccionResponse;
import com.bank.mini_bank.service.RecargaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/recargas")
@RequiredArgsConstructor
public class RecargaController {

    private final RecargaService recargaService;

    // TODO paso 5: reemplazar @RequestParam usuarioId por extracción del JWT
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransaccionResponse recargar(@RequestParam UUID usuarioId,
                                         @Valid @RequestBody RecargaRequest request) {
        return recargaService.recargar(usuarioId, request);
    }
}
