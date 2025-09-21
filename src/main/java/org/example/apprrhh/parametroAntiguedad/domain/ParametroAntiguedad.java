package org.example.apprrhh.parametroAntiguedad.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "parametro_antiguedad")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParametroAntiguedad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idParam;

    @Column(nullable = false)
    private LocalDate vigenciaDesde;

    @Column(nullable = false)
    private LocalDate vigenciaHasta;

    @Column(nullable = false)
    private Integer aniosDesde;

    @Column(nullable = false)
    private Integer aniosHasta;

    @Column(nullable = false)
    private Double porcentaje;
}