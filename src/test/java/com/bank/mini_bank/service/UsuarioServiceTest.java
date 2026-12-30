package com.bank.mini_bank.service;

import com.bank.mini_bank.dto.RegistroRequest;
import com.bank.mini_bank.dto.UsuarioResponse;
import com.bank.mini_bank.entity.Usuario;
import com.bank.mini_bank.enums.Divisa;
import com.bank.mini_bank.exception.CorreoYaRegistradoException;
import com.bank.mini_bank.exception.UsuarioNoEncontradoException;
import com.bank.mini_bank.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    UsuarioRepository usuarioRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    UsuarioService usuarioService;

    private RegistroRequest requestValido() {
        return new RegistroRequest(
                "Juan", "Vargas",
                LocalDate.of(2000, 5, 15),
                "juan@test.com",
                "password123",
                null
        );
    }

    @Test
    void registrar_correoNuevo_crea3Cuentas() {
        when(usuarioRepository.existsByCorreo("juan@test.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("$2a$hash");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));

        UsuarioResponse response = usuarioService.registrar(requestValido());

        assertThat(response.cuentas()).hasSize(3);
        assertThat(response.cuentas()).extracting("divisa")
                .containsExactlyInAnyOrder(Divisa.COP, Divisa.USD, Divisa.EUR);
        assertThat(response.correo()).isEqualTo("juan@test.com");
    }

    @Test
    void registrar_correoNuevo_hashContrasena() {
        when(usuarioRepository.existsByCorreo(anyString())).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("$2a$hash");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));

        usuarioService.registrar(requestValido());

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        assertThat(captor.getValue().getContrasenaHash()).isEqualTo("$2a$hash");
        assertThat(captor.getValue().getContrasenaHash()).doesNotContain("password123");
    }

    @Test
    void registrar_correoExistente_lanzaCorreoYaRegistrado() {
        when(usuarioRepository.existsByCorreo("juan@test.com")).thenReturn(true);

        assertThatThrownBy(() -> usuarioService.registrar(requestValido()))
                .isInstanceOf(CorreoYaRegistradoException.class);
    }

    @Test
    void buscarPorId_usuarioExiste_devuelveResponse() {
        UUID id = UUID.randomUUID();
        Usuario usuario = Usuario.builder()
                .id(id).nombre("Juan").apellido("Vargas")
                .correo("juan@test.com").contrasenaHash("hash")
                .fechaNacimiento(LocalDate.of(2000, 5, 15))
                .build();

        when(usuarioRepository.findById(id)).thenReturn(Optional.of(usuario));

        UsuarioResponse response = usuarioService.buscarPorId(id);

        assertThat(response.id()).isEqualTo(id);
        assertThat(response.correo()).isEqualTo("juan@test.com");
    }

    @Test
    void buscarPorId_usuarioNoExiste_lanzaExcepcion() {
        UUID id = UUID.randomUUID();
        when(usuarioRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> usuarioService.buscarPorId(id))
                .isInstanceOf(UsuarioNoEncontradoException.class);
    }
}
