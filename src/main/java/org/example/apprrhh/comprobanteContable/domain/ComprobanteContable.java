package org.example.apprrhh.comprobanteContable.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.apprrhh.nomina.domain.Nomina;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "comprobante_contable")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComprobanteContable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_comprobante")
    private Long idComprobante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_nomina", nullable = false)
    private Nomina nomina;

    @Column(nullable = false, unique = true, length = 50)
    private String numero;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(name = "total_debito", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalDebito;

    @Column(name = "total_credito", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalCredito;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoComprobante estado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reversa_de")
    private ComprobanteContable reversaDe;
}