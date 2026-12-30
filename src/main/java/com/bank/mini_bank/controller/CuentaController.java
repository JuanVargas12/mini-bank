package com.bank.mini_bank.controller;

import com.bank.mini_bank.dto.CuentaResponse;
import com.bank.mini_bank.dto.TransaccionResponse;
import com.bank.mini_bank.service.CuentaService;
import com.bank.mini_bank.service.TransaccionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cuentas")
@RequiredArgsConstructor
public class CuentaController {

    private final CuentaService cuentaService;
    private final TransaccionService transaccionService;

    // TODO paso 5: reemplazar @RequestParam usuarioId por extracción del JWT
    @GetMapping
    public List<CuentaResponse> listar(@RequestParam UUID usuarioId) {
        return cuentaService.listar(usuarioId);
    }

    @GetMapping("/{id}")
    public CuentaResponse buscar(@PathVariable UUID id,
                                  @RequestParam UUID usuarioId) {
        return cuentaService.buscarPorId(id, usuarioId);
    }

    @GetMapping("/{cuentaId}/transacciones")
    public Page<TransaccionResponse> historial(
            @PathVariable UUID cuentaId,
            @RequestParam UUID usuarioId,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamano) {
        cuentaService.buscarPorId(cuentaId, usuarioId); // verifica propiedad
        return transaccionService.historial(cuentaId, pagina, tamano);
    }
}
