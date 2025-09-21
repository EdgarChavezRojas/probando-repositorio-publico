package org.example.apprrhh.empleadoBeneficio.domain;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class EmpleadoBeneficioId implements Serializable {
    private Long idEmpleado;
    private Long idBeneficio;
}