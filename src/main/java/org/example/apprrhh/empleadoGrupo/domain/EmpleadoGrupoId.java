package org.example.apprrhh.empleadoGrupo.domain;

import jakarta.persistence.Embeddable;

import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@EqualsAndHashCode
public class EmpleadoGrupoId implements Serializable {
    private Long idEmpleado;
    private Long idGrupo;
}