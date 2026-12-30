package com.bank.mini_bank.controller;

import com.bank.mini_bank.dto.UsuarioResponse;
import com.bank.mini_bank.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping("/me")
    public UsuarioResponse me(Authentication auth) {
        UUID usuarioId = (UUID) auth.getPrincipal();
        return usuarioService.buscarPorId(usuarioId);
    }
}
