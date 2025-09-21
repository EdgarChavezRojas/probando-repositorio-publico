package org.example.apprrhh.jornadaDiaria.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.apprrhh.empleado.domain.Empleado;


import java.time.LocalDate;

@Entity
@Table(name = "jornada_diaria",
        uniqueConstraints = @UniqueConstraint(columnNames = {"id_empleado", "fecha"}))
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class JornadaDiaria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_jornada")
    private Long idJornada;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(name = "min_trabajados", nullable = false)
    private int minTrabajados;

    @Column(name = "min_tarde", nullable = false)
    private int minTarde;

    @Column(name = "min_hextra", nullable = false)
    private int minHextra;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoJornada estado;

    @Column(length = 500)
    private String observacion;
}