package com.bank.mini_bank.controller;

import com.bank.mini_bank.dto.RegistroRequest;
import com.bank.mini_bank.dto.UsuarioResponse;
import com.bank.mini_bank.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioService usuarioService;

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registro(@Valid @RequestBody RegistroRequest request) {
        return usuarioService.registrar(request);
    }

    // POST /api/v1/auth/login → se implementa en paso 5 (JWT)
}
