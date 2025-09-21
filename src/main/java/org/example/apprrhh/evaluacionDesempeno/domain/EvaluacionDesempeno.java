package org.example.apprrhh.evaluacionDesempeno.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.example.apprrhh.empleado.domain.Empleado;

@Entity
@Table(name = "evaluacion_desempeno")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EvaluacionDesempeno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_evaluacion")
    private Long idEvaluacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @NotBlank
    @Column(nullable = false)
    private String periodo;

    @NotNull
    @PositiveOrZero
    @Column(name = "puntaje_total", nullable = false)
    private Double puntajeTotal;

    @Size(max = 500)
    private String comentarios;
}