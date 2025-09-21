package org.example.apprrhh.horarioEmpleado.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.apprrhh.calendarioLaboral.domain.CalendarioLaboral;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.reglaAsistencia.domain.ReglaAsistencia;


import java.time.LocalTime;

@Entity
@Table(name = "horario_empleado")
@Data
@NoArgsConstructor @AllArgsConstructor @Builder
public class HorarioEmpleado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idHorarioEmpleado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cal", nullable = false)
    private CalendarioLaboral calendarioLaboral;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_regla", nullable = false)
    private ReglaAsistencia reglaAsistencia;

    @Column(nullable = false)
    private Integer diaSemana; // 0 = Lunes ... 6 = Domingo

    @Column(nullable = false)
    private LocalTime horaInicio;

    @Column(nullable = false)
    private LocalTime horaFin;

    @Column
    private Integer toleranciaMinOverride;

    @Column(nullable = false)
    private Boolean obligatorio;
}