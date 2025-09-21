package org.example.apprrhh.capacitacion.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.apprrhh.curso.domain.Curso;
import org.example.apprrhh.empleado.domain.Empleado;

import java.time.LocalDate;

@Entity
@Table(name = "capacitacion")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Capacitacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_capacitacion")
    private Long idCapacitacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "id_empleado", nullable = true)
    private Empleado empleado;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "id_curso", nullable = true)
    private Curso curso;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column
    private Double resultado;

    @Column(nullable = false)
    private Boolean certificado;
}