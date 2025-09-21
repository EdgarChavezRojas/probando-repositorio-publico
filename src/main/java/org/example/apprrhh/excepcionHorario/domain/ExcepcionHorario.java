package org.example.apprrhh.excepcionHorario.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.apprrhh.empleado.domain.Empleado;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "excepcion_horario")
@Data
@NoArgsConstructor @AllArgsConstructor @Builder
public class ExcepcionHorario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idExcepcionHorario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column
    private LocalTime horaInicio;

    @Column
    private LocalTime horaFin;

    @Column(nullable = false, length = 255)
    private String motivo;
}