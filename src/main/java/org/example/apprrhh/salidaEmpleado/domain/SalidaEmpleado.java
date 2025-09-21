package org.example.apprrhh.salidaEmpleado.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.example.apprrhh.auth.domain.Usuario;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.tipoSalida.domain.TipoSalida;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "salida_empleado")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SalidaEmpleado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_salida")
    private Long idSalida;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tipo_salida", nullable = false)
    private TipoSalida tipoSalida;

    @NotNull(message = "La fecha es obligatoria")
    @Column(nullable = false)
    private LocalDate fecha;

    @NotNull(message = "La hora de inicio es obligatoria")
    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @NotNull(message = "La hora de fin es obligatoria")
    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "autorizado_por", nullable = false)
    private Usuario autorizadoPor;
}