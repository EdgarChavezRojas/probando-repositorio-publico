package org.example.apprrhh.empleadoFeature.domain;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;


@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmpleadoFeatureId implements Serializable {
    @Column(name = "id_empleado")
    private Long idEmpleado;

    @Column(name = "id_feature")
    private Long idFeature;
}