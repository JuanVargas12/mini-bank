package com.bank.mini_bank.entity;

import com.bank.mini_bank.enums.Divisa;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tasa_cambio")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TasaCambio {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Divisa divisaOrigen;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Divisa divisaDestino;

    @Column(nullable = false, precision = 19, scale = 8)
    private BigDecimal tasa;

    @Column(nullable = false)
    private LocalDateTime fecha;
}
