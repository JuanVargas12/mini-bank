package com.bank.mini_bank.service;

import com.bank.mini_bank.entity.TasaCambio;
import com.bank.mini_bank.enums.Divisa;
import com.bank.mini_bank.exception.TasaCambioNoDisponibleException;
import com.bank.mini_bank.repository.TasaCambioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TasaCambioServiceTest {

    @Mock
    TasaCambioRepository tasaCambioRepository;

    @InjectMocks
    TasaCambioService tasaCambioService;

    @Test
    void obtenerTasa_mismaDivisa_devuelveUno() {
        BigDecimal tasa = tasaCambioService.obtenerTasa(Divisa.COP, Divisa.COP);
        assertThat(tasa).isEqualByComparingTo(BigDecimal.ONE);
    }

    @Test
    void obtenerTasa_divisasDistintas_devuelveTasaDeBD() {
        TasaCambio tasaEntidad = TasaCambio.builder()
                .id(UUID.randomUUID())
                .divisaOrigen(Divisa.COP)
                .divisaDestino(Divisa.USD)
                .tasa(new BigDecimal("0.00025"))
                .fecha(LocalDateTime.now())
                .build();

        when(tasaCambioRepository.findFirstByDivisaOrigenAndDivisaDestinoOrderByFechaDesc(Divisa.COP, Divisa.USD))
                .thenReturn(Optional.of(tasaEntidad));

        BigDecimal resultado = tasaCambioService.obtenerTasa(Divisa.COP, Divisa.USD);

        assertThat(resultado).isEqualByComparingTo("0.00025");
    }

    @Test
    void obtenerTasa_sinRegistroEnBD_lanzaExcepcion() {
        when(tasaCambioRepository.findFirstByDivisaOrigenAndDivisaDestinoOrderByFechaDesc(Divisa.USD, Divisa.EUR))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> tasaCambioService.obtenerTasa(Divisa.USD, Divisa.EUR))
                .isInstanceOf(TasaCambioNoDisponibleException.class);
    }
}
