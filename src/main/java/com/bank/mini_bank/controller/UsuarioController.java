package com.bank.mini_bank.controller;

import com.bank.mini_bank.dto.UsuarioResponse;
import com.bank.mini_bank.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    // TODO paso 5: reemplazar @RequestParam por extracción del JWT
    // UUID usuarioId = jwtService.extraerUsuarioId(token)
    @GetMapping("/me")
    public UsuarioResponse me(@RequestParam UUID usuarioId) {
        return usuarioService.buscarPorId(usuarioId);
    }
}
