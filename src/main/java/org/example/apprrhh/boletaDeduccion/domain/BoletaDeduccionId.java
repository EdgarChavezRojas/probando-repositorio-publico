package org.example.apprrhh.boletaDeduccion.domain;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class BoletaDeduccionId implements Serializable {
    private Long idBoleta;
    private Long idDeduccion;
}