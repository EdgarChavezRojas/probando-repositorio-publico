package org.example.apprrhh.empleadoFeature.domain;

import jakarta.persistence.*;
import lombok.*;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.feature.domain.Feature;

import java.time.LocalDateTime;


@Entity
@Table(name = "empleado_feature")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmpleadoFeature {

    @EmbeddedId
    private EmpleadoFeatureId idEmpleadoFeature;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idEmpleado")
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idFeature")
    @JoinColumn(name = "id_feature", nullable = false)
    private Feature feature;

    @Column(columnDefinition = "jsonb", nullable = false)
    private String valorJson;

    @Column(nullable = false)
    private LocalDateTime ts;
}