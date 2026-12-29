package com.bank.mini_bank.entity;

import com.bank.mini_bank.enums.Divisa;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(
    name = "cuenta",
    uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "divisa"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cuenta {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Divisa divisa;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal saldo;
}
