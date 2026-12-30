package com.bank.mini_bank.service;

import com.bank.mini_bank.dto.LoginRequest;
import com.bank.mini_bank.dto.LoginResponse;
import com.bank.mini_bank.entity.Usuario;
import com.bank.mini_bank.exception.CredencialesInvalidasException;
import com.bank.mini_bank.exception.UsuarioNoEncontradoException;
import com.bank.mini_bank.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByCorreo(request.correo())
                .orElseThrow(CredencialesInvalidasException::new);

        if (!passwordEncoder.matches(request.contrasena(), usuario.getContrasenaHash())) {
            throw new CredencialesInvalidasException();
        }

        String token = jwtService.generar(usuario.getId());
        return new LoginResponse(token, "Bearer", 900);
    }
}
