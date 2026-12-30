package com.bank.mini_bank.controller;

import com.bank.mini_bank.dto.LoginRequest;
import com.bank.mini_bank.dto.LoginResponse;
import com.bank.mini_bank.dto.RegistroRequest;
import com.bank.mini_bank.dto.UsuarioResponse;
import com.bank.mini_bank.service.AuthService;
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
    private final AuthService authService;

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registro(@Valid @RequestBody RegistroRequest request) {
        return usuarioService.registrar(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
