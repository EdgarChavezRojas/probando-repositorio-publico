package org.example.apprrhh.empleadoGrupo.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.grupoPlanilla.domain.GrupoPlanilla;

import java.time.LocalDate;

@Entity
@Table(name = "empleado_grupo")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class EmpleadoGrupo {

    @EmbeddedId
    private EmpleadoGrupoId idEmpleadoGrupo;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idEmpleado")
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idGrupo")
    @JoinColumn(name = "id_grupo", nullable = false)
    private GrupoPlanilla grupoPlanilla;

    @NotNull
    @Column(name = "vigente_desde", nullable = false)
    private LocalDate vigenteDesde;

    @Column(name = "vigente_hasta")
    private LocalDate vigenteHasta;
}