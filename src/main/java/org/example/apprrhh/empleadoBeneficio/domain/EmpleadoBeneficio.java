package org.example.apprrhh.empleadoBeneficio.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.example.apprrhh.beneficio.domain.Beneficio;
import org.example.apprrhh.empleado.domain.Empleado;

import java.time.LocalDate;

@Entity
@Table(name = "empleado_beneficio")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmpleadoBeneficio {

    @EmbeddedId
    private EmpleadoBeneficioId idEmpleadoBeneficio;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idEmpleado")
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idBeneficio")
    @JoinColumn(name = "id_beneficio", nullable = false)
    private Beneficio beneficio;

    @NotNull
    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDate fechaFin;
}