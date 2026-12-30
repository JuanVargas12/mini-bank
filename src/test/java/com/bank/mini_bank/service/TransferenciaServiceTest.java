package com.bank.mini_bank.service;

import com.bank.mini_bank.dto.TransaccionResponse;
import com.bank.mini_bank.dto.TransferenciaRequest;
import com.bank.mini_bank.entity.Cuenta;
import com.bank.mini_bank.entity.Transaccion;
import com.bank.mini_bank.entity.Usuario;
import com.bank.mini_bank.enums.Divisa;
import com.bank.mini_bank.exception.CuentaNoEncontradaException;
import com.bank.mini_bank.exception.SaldoInsuficienteException;
import com.bank.mini_bank.exception.TransferenciaInvalidaException;
import com.bank.mini_bank.repository.CuentaRepository;
import com.bank.mini_bank.repository.TransaccionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferenciaServiceTest {

    @Mock CuentaRepository cuentaRepository;
    @Mock TransaccionRepository transaccionRepository;
    @Mock TasaCambioService tasaCambioService;

    @InjectMocks
    TransferenciaService transferenciaService;

    UUID usuarioId;
    UUID origenId;
    UUID destinoId;
    Cuenta origen;
    Cuenta destino;

    @BeforeEach
    void setUp() {
        usuarioId = UUID.randomUUID();
        // UUIDs fijos garantizan que origenId < destinoId → el service siempre
        // adquiere el lock de origen primero, haciendo los stubs predecibles
        origenId  = UUID.fromString("00000000-0000-0000-0000-000000000001");
        destinoId = UUID.fromString("00000000-0000-0000-0000-000000000002");

        Usuario juan = Usuario.builder()
                .id(usuarioId).nombre("Juan").apellido("Vargas")
                .correo("juan@test.com").contrasenaHash("hash")
                .fechaNacimiento(LocalDate.of(2000, 1, 1))
                .build();

        Usuario maria = Usuario.builder()
                .id(UUID.randomUUID()).nombre("Maria").apellido("Lopez")
                .correo("maria@test.com").contrasenaHash("hash")
                .fechaNacimiento(LocalDate.of(1998, 1, 1))
                .build();

        origen = Cuenta.builder()
                .id(origenId).usuario(juan)
                .divisa(Divisa.COP).saldo(new BigDecimal("500000"))
                .build();

        destino = Cuenta.builder()
                .id(destinoId).usuario(maria)
                .divisa(Divisa.COP).saldo(BigDecimal.ZERO)
                .build();
    }

    @Test
    void transferir_saldoSuficiente_debitaOrigenYacreditaDestino() {
        when(cuentaRepository.findByIdForUpdate(origenId)).thenReturn(Optional.of(origen));
        when(cuentaRepository.findByIdForUpdate(destinoId)).thenReturn(Optional.of(destino));
        when(tasaCambioService.obtenerTasa(Divisa.COP, Divisa.COP)).thenReturn(BigDecimal.ONE);
        when(transaccionRepository.save(any(Transaccion.class))).thenAnswer(i -> i.getArgument(0));

        TransferenciaRequest request = new TransferenciaRequest(origenId, destinoId, new BigDecimal("100000"));
        TransaccionResponse response = transferenciaService.transferir(usuarioId, request);

        assertThat(origen.getSaldo()).isEqualByComparingTo("400000");
        assertThat(destino.getSaldo()).isEqualByComparingTo("100000");
        assertThat(response.contraparte()).isEqualTo("Maria Lopez");
    }

    @Test
    void transferir_saldoInsuficiente_lanzaExcepcion() {
        // Service fetchea ambas cuentas con lock ANTES de validar saldo
        when(cuentaRepository.findByIdForUpdate(origenId)).thenReturn(Optional.of(origen));
        when(cuentaRepository.findByIdForUpdate(destinoId)).thenReturn(Optional.of(destino));
        // No stub para obtenerTasa — el service valida saldo ANTES de consultar la tasa

        TransferenciaRequest request = new TransferenciaRequest(origenId, destinoId, new BigDecimal("999999999"));

        assertThatThrownBy(() -> transferenciaService.transferir(usuarioId, request))
                .isInstanceOf(SaldoInsuficienteException.class);
    }

    @Test
    void transferir_mismaCuenta_lanzaExcepcion() {
        // request usa origenId para ambos → service llama findByIdForUpdate(origenId) dos veces
        when(cuentaRepository.findByIdForUpdate(origenId)).thenReturn(Optional.of(origen));

        TransferenciaRequest request = new TransferenciaRequest(origenId, origenId, new BigDecimal("1000"));

        assertThatThrownBy(() -> transferenciaService.transferir(usuarioId, request))
                .isInstanceOf(TransferenciaInvalidaException.class);
    }

    @Test
    void transferir_cuentaOrigenNoPertenece_lanzaExcepcion() {
        UUID otroUsuarioId = UUID.randomUUID();
        // Service fetchea AMBAS cuentas con lock antes de verificar propiedad
        when(cuentaRepository.findByIdForUpdate(origenId)).thenReturn(Optional.of(origen));
        when(cuentaRepository.findByIdForUpdate(destinoId)).thenReturn(Optional.of(destino));

        TransferenciaRequest request = new TransferenciaRequest(origenId, destinoId, new BigDecimal("1000"));

        assertThatThrownBy(() -> transferenciaService.transferir(otroUsuarioId, request))
                .isInstanceOf(TransferenciaInvalidaException.class)
                .hasMessageContaining("no pertenece");
    }

    @Test
    void transferir_cuentaOrigenNoExiste_lanzaExcepcion() {
        // UUIDs fijos garantizan que origen (001) se fetchea antes que destino (002)
        when(cuentaRepository.findByIdForUpdate(origenId)).thenReturn(Optional.empty());

        TransferenciaRequest request = new TransferenciaRequest(origenId, destinoId, new BigDecimal("1000"));

        assertThatThrownBy(() -> transferenciaService.transferir(usuarioId, request))
                .isInstanceOf(CuentaNoEncontradaException.class);
    }
}
