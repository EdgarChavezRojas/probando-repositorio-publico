package org.example.apprrhh.boletaIngreso.domain;

import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BoletaIngresoId implements Serializable {
    private Long boletaId;
    private Long ingresoId;
}