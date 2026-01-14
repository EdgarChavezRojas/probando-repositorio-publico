package org.example.apprrhh.liquidacionAsistencia.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.apprrhh.liquidacionAsistenciaDetalle.domain.LiquidacionAsistenciaDetalle;
import org.example.apprrhh.nomina.domain.Nomina;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "liquidacion_asistencia")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LiquidacionAsistencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idLiquidacionAsistencia;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_nomina", nullable = false)
    private Nomina nomina;

    @Column(nullable = false, length = 20)
    private String periodo; // Ej: 2025-08

    @Column(nullable = false)
    private LocalDate fechaProceso;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoLiquidacion estado;

    @OneToMany(mappedBy = "liquidacionAsistencia", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<LiquidacionAsistenciaDetalle> detalles = new ArrayList<>();
}