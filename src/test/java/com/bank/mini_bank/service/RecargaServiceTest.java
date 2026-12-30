package com.bank.mini_bank.service;

import com.bank.mini_bank.dto.RecargaRequest;
import com.bank.mini_bank.dto.TransaccionResponse;
import com.bank.mini_bank.entity.Cuenta;
import com.bank.mini_bank.entity.Transaccion;
import com.bank.mini_bank.entity.Usuario;
import com.bank.mini_bank.enums.Divisa;
import com.bank.mini_bank.enums.EstadoTransaccion;
import com.bank.mini_bank.enums.TipoTransaccion;
import com.bank.mini_bank.exception.CuentaNoEncontradaException;
import com.bank.mini_bank.repository.CuentaRepository;
import com.bank.mini_bank.repository.TransaccionRepository;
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
class RecargaServiceTest {

    @Mock CuentaRepository cuentaRepository;
    @Mock TransaccionRepository transaccionRepository;

    @InjectMocks
    RecargaService recargaService;

    @Test
    void recargar_pseAprueba_aumentaSaldoCop() {
        UUID usuarioId = UUID.randomUUID();
        Usuario usuario = Usuario.builder()
                .id(usuarioId).nombre("Juan").apellido("Vargas")
                .correo("juan@test.com").contrasenaHash("hash")
                .fechaNacimiento(LocalDate.of(2000, 1, 1))
                .build();

        Cuenta cuentaCop = Cuenta.builder()
                .id(UUID.randomUUID()).usuario(usuario)
                .divisa(Divisa.COP).saldo(BigDecimal.ZERO)
                .build();

        when(cuentaRepository.findByUsuarioIdAndDivisa(usuarioId, Divisa.COP))
                .thenReturn(Optional.of(cuentaCop));
        when(transaccionRepository.save(any(Transaccion.class))).thenAnswer(i -> i.getArgument(0));

        TransaccionResponse response = recargaService.recargar(usuarioId, new RecargaRequest(new BigDecimal("500000")));

        assertThat(cuentaCop.getSaldo()).isEqualByComparingTo("500000");
        assertThat(response.tipo()).isEqualTo(TipoTransaccion.RECARGA);
        assertThat(response.estado()).isEqualTo(EstadoTransaccion.COMPLETADA);
        assertThat(response.divisa()).isEqualTo(Divisa.COP);
        assertThat(response.contraparte()).isNull();
    }

    @Test
    void recargar_sinCuentaCop_lanzaExcepcion() {
        UUID usuarioId = UUID.randomUUID();
        when(cuentaRepository.findByUsuarioIdAndDivisa(usuarioId, Divisa.COP))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> recargaService.recargar(usuarioId, new RecargaRequest(new BigDecimal("100000"))))
                .isInstanceOf(CuentaNoEncontradaException.class);
    }
}
