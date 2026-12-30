package com.bank.mini_bank.controller;

import com.bank.mini_bank.dto.AsistenteRequest;
import com.bank.mini_bank.dto.AsistenteResponse;
import com.bank.mini_bank.service.AsistenteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/asistente")
@RequiredArgsConstructor
public class AsistenteController {

    private final AsistenteService asistenteService;

    @PostMapping
    public AsistenteResponse preguntar(@Valid @RequestBody AsistenteRequest request) {
        return asistenteService.preguntar(request);
    }
}
