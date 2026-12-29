package com.bank.mini_bank.entity;

import com.bank.mini_bank.enums.EstadoTransaccion;
import com.bank.mini_bank.enums.TipoTransaccion;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "transaccion")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaccion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Null en recargas PSE (no hay cuenta origen)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cuenta_origen_id")
    private Cuenta cuentaOrigen;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cuenta_destino_id", nullable = false)
    private Cuenta cuentaDestino;

    // Null en recargas PSE
    @Column(precision = 19, scale = 4)
    private BigDecimal montoOrigen;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal montoDestino;

    // 1 cuando origen y destino tienen la misma divisa
    @Column(nullable = false, precision = 19, scale = 8)
    private BigDecimal tasaUsada;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoTransaccion tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoTransaccion estado;

    @Column(nullable = false)
    private LocalDateTime fecha;
}
