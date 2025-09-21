package org.example.apprrhh.movVacacional.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.politicaVacaciones.domain.PoliticaVacaciones;

import java.time.LocalDate;

@Entity
@Table(name = "mov_vacacional")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class MovVacacional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idMov;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_politica")
    private PoliticaVacaciones politica;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoMovimiento tipo;

    @Column(nullable = false)
    private int dias;

    @Column(nullable = false)
    private LocalDate fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrigenMovimiento origen;

    @Column(name = "id_origen")
    private Long idOrigen;
}