package com.bank.mini_bank.service;

import com.bank.mini_bank.dto.CuentaResponse;
import com.bank.mini_bank.dto.RegistroRequest;
import com.bank.mini_bank.dto.UsuarioResponse;
import com.bank.mini_bank.entity.Cuenta;
import com.bank.mini_bank.entity.Usuario;
import com.bank.mini_bank.enums.Divisa;
import com.bank.mini_bank.exception.CorreoYaRegistradoException;
import com.bank.mini_bank.exception.UsuarioNoEncontradoException;
import com.bank.mini_bank.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UsuarioResponse registrar(RegistroRequest request) {
        if (usuarioRepository.existsByCorreo(request.correo())) {
            throw new CorreoYaRegistradoException(request.correo());
        }

        Usuario usuario = Usuario.builder()
                .nombre(request.nombre())
                .apellido(request.apellido())
                .fechaNacimiento(request.fechaNacimiento())
                .correo(request.correo())
                .contrasenaHash(passwordEncoder.encode(request.contrasena()))
                .fotoDocumento(request.fotoDocumento())
                .build();

        // Crear las 3 cuentas y agregarlas al usuario (cascade las guarda junto con el usuario)
        Arrays.stream(Divisa.values()).forEach(divisa -> {
            Cuenta cuenta = Cuenta.builder()
                    .usuario(usuario)
                    .divisa(divisa)
                    .saldo(BigDecimal.ZERO)
                    .build();
            usuario.getCuentas().add(cuenta);
        });

        usuarioRepository.save(usuario);

        return toResponse(usuario);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(UUID id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNoEncontradoException(id.toString()));
        return toResponse(usuario);
    }

    public Usuario buscarEntidadPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new UsuarioNoEncontradoException(correo));
    }

    private UsuarioResponse toResponse(Usuario usuario) {
        List<CuentaResponse> cuentas = usuario.getCuentas().stream()
                .map(c -> new CuentaResponse(c.getId(), c.getDivisa(), c.getSaldo()))
                .toList();
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getCorreo(),
                cuentas
        );
    }
}
