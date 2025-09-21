package org.example.apprrhh.recomendacionCurso.domain;

import jakarta.persistence.*;

import lombok.*;
import org.example.apprrhh.curso.domain.Curso;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.modeloIA.domain.ModeloIA;

import java.time.LocalDate;

@Entity
@Table(name = "recomendacion_curso")
@Data
@NoArgsConstructor @AllArgsConstructor @Builder
public class RecomendacionCurso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rec")
    private Long idRec;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_curso", nullable = false)
    private Curso curso;

    @Column(nullable = false)
    private Double score;

    @Column(nullable = false)
    private LocalDate fecha;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_modelo", nullable = false)
    private ModeloIA modeloIA;
    private Boolean aceptada;
}